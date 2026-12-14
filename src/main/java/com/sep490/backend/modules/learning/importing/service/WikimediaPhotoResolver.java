/**
 * Lấy URL ảnh, tác giả, giấy phép từ trang Wikimedia (có giới hạn tốc độ).
 */
package com.sep490.backend.modules.learning.importing.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.*;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;
import javax.imageio.ImageIO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/** Resolves each Commons file against official imageinfo before making it public. */
@Component
public class WikimediaPhotoResolver {
  private final ObjectMapper json;
  private final HttpClient http;
  private final Predicate<String> publicHost;
  private final AtomicLong nextRequestAt=new AtomicLong();
  private final AtomicLong rateLimitedUntil=new AtomicLong();
  private final AtomicInteger downloaded=new AtomicInteger();
  @Value("${app.course-packages.media-cache:course-package-media-cache}") private Path cache;

  @Autowired
  public WikimediaPhotoResolver(ObjectMapper json) {
    this(json,HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5))
        .followRedirects(HttpClient.Redirect.NEVER).build(),WikimediaPhotoResolver::publicDns);
  }

  WikimediaPhotoResolver(ObjectMapper json,HttpClient http) {this(json,http,WikimediaPhotoResolver::publicDns);}
  WikimediaPhotoResolver(ObjectMapper json,HttpClient http,Predicate<String> publicHost) {
    this.json=json;this.http=http;this.publicHost=publicHost;
  }

  /** Kết quả tra ảnh. */
  public record Resolution(String status,String resolvedUrl,String sourcePage,String author,
      String licenseName,String licenseUrl,String error) {
    /** Kết quả chờ xử lý. */
    public static Resolution pending(String page,String reason) {
      return new Resolution("PENDING_VERIFICATION",null,page,null,null,null,reason);
    }
  }

  /** Tra ảnh. */
  public Resolution resolve(String sourceUrl,String sourcePage) {
    try {
      if(System.currentTimeMillis()<rateLimitedUntil.get())
        return Resolution.pending(sourcePage,"Wikimedia rate limit; retry on a later startup");
      URI page=URI.create(sourcePage);
      if (!"https".equals(page.getScheme()) || !"commons.wikimedia.org".equalsIgnoreCase(page.getHost())
          || !page.getPath().startsWith("/wiki/File:"))
        return Resolution.pending(sourcePage,"Unsupported source page");
      String title=URLDecoder.decode(page.getRawPath().substring("/wiki/".length()),StandardCharsets.UTF_8);
      URI api=URI.create("https://commons.wikimedia.org/w/api.php?action=query&format=json&prop=imageinfo&iiprop=url%7Cextmetadata%7Cmime%7Csize%7Cthumbmime&iiurlwidth=1024&titles="
          +URLEncoder.encode(title,StandardCharsets.UTF_8));
      JsonNode response=json.readTree(get(api,1024*1024));
      JsonNode pages=response.path("query").path("pages");
      if (!pages.isObject() || pages.isEmpty()) return Resolution.pending(sourcePage,"No Commons file metadata");
      JsonNode file=pages.elements().next().path("imageinfo").path(0);
      JsonNode metadata=file.path("extmetadata");
      String author=plain(metadata.path("Artist").path("value").asText(""));
      String license=plain(metadata.path("LicenseShortName").path("value").asText(""));
      String licenseUrl=metadata.path("LicenseUrl").path("value").asText("");
      String copyrighted=plain(metadata.path("Copyrighted").path("value").asText(""));
      String original=file.path("url").asText("");
      if (author.isBlank() || !allowedLicense(license,licenseUrl,copyrighted))
        return Resolution.pending(sourcePage,"Missing author or unsupported license: "+license);
      URI image=URI.create(original);
      if (!image.getHost().equalsIgnoreCase("upload.wikimedia.org") || !image.getPath().startsWith("/wikipedia/commons/"))
        return Resolution.pending(sourcePage,"Commons metadata returned unexpected image URL");
      if (!sameFile(sourceUrl,original))
        return Resolution.pending(sourcePage,"Source URL differs from Commons original image");
      String mime=file.path("mime").asText("");
      if (!Set.of("image/jpeg","image/png","image/webp").contains(mime))
        return Resolution.pending(sourcePage,"Unsupported image MIME: "+mime);
      String downloadUrl=original;
      if(file.path("size").asLong(Long.MAX_VALUE)>8L*1024*1024) {
        downloadUrl=file.path("thumburl").asText("");
        mime=file.path("thumbmime").asText(mime);
        if(downloadUrl.isBlank())return Resolution.pending(sourcePage,"No bounded Commons thumbnail available");
      }
      URI download=URI.create(downloadUrl);
      if(!allowedImageUri(download))
        return Resolution.pending(sourcePage,"Unexpected Commons thumbnail URL");
      String key=hex(MessageDigest.getInstance("SHA-256").digest(downloadUrl.getBytes(StandardCharsets.UTF_8)));
      Files.createDirectories(cache);
      Path target=cache.resolve(key+".img");
      if (!Files.isRegularFile(target) || Files.size(target)>8L*1024*1024
          || !signature(Files.readAllBytes(target),mime)) {
        byte[] bytes=get(download,8*1024*1024);
        if (!signature(bytes,mime)) return Resolution.pending(sourcePage,"Image MIME and signature mismatch");
        Path temporary=Files.createTempFile(cache,key,".tmp");
        try {Files.write(temporary,bytes);Files.move(temporary,target,StandardCopyOption.REPLACE_EXISTING);}
        finally {Files.deleteIfExists(temporary);}
        downloaded.incrementAndGet();
      }
      return new Resolution("RESOLVED","/media/package-cache/"+key+".img",sourcePage,author,license,licenseUrl,null);
    } catch (Exception ex) {return Resolution.pending(sourcePage,ex.getMessage()==null?ex.getClass().getSimpleName():ex.getMessage());}
  }

  public int downloadedCount() {return downloaded.get();}

  private byte[] get(URI uri,int limit) throws Exception {return get(uri,limit,0);}

  private byte[] get(URI uri,int limit,int redirects) throws Exception {
    if (!allowedRequestUri(uri))
      throw new IOException("Unapproved remote host");
    if(!publicHost.test(uri.getHost()))throw new IOException("Unsafe remote address");
    var request=HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(15))
        .header("User-Agent","HolaVietnamese-CoursePackage/1.0 (https://holavietnamese.online; licensed educational media)").GET().build();
    Exception last=null;
    for(int attempt=0;attempt<2;attempt++) try {
      long wait=nextRequestAt.get()-System.currentTimeMillis();
      if(wait>0)Thread.sleep(Math.min(wait,1000));
      nextRequestAt.set(System.currentTimeMillis()+350);
      var response=http.send(request,HttpResponse.BodyHandlers.ofInputStream());
      try (var input=response.body()) {
        if(response.statusCode()==429) {
          long seconds=60;
          try {seconds=Long.parseLong(response.headers().firstValue("Retry-After").orElse("60"));}
          catch(NumberFormatException ignored) {}
          rateLimitedUntil.set(System.currentTimeMillis()+Math.min(Math.max(seconds,1),600)*1000);
          throw new RateLimitedException();
        }
        if(response.statusCode()>=300 && response.statusCode()<400) {
          String location=response.headers().firstValue("Location").orElse("");
          if(redirects>=2 || location.isBlank())throw new IOException("Unsafe or excessive image redirect");
          URI target=uri.resolve(location);
          if(!allowedRequestUri(target))throw new IOException("Unsafe image redirect");
          return get(target,limit,redirects+1);
        }
        if(response.statusCode()==403 || response.statusCode()==404)
          throw new PermanentHttpException(response.statusCode());
        if(response.statusCode()!=200)throw new IOException("HTTP "+response.statusCode());
        if(!"commons.wikimedia.org".equalsIgnoreCase(uri.getHost())) {
          String type=response.headers().firstValue("Content-Type").orElse("").split(";")[0].trim();
          if(!Set.of("image/jpeg","image/png","image/webp").contains(type))
            throw new IOException("Unexpected image Content-Type: "+type);
        }
        var output=new ByteArrayOutputStream();byte[] buffer=new byte[8192];int n;
        while((n=input.read(buffer))!=-1) {if(output.size()+n>limit)throw new IOException("Response too large");output.write(buffer,0,n);}
        return output.toByteArray();
      }
    } catch(RateLimitedException ex) {throw ex;}
    catch(PermanentHttpException ex) {throw ex;}
    catch(Exception ex) {last=ex;}
    throw last;
  }

  private static final class RateLimitedException extends IOException {
    RateLimitedException() {super("HTTP 429; retry after Wikimedia rate limit");}
  }
  private static final class PermanentHttpException extends IOException {
    PermanentHttpException(int status) {super("HTTP "+status);}
  }

  private static boolean allowedImageUri(URI uri) {
    if(uri==null || !"https".equalsIgnoreCase(uri.getScheme()) || uri.getUserInfo()!=null || uri.getPort()!=-1)
      return false;
    String host=uri.getHost();
    return host!=null && Set.of("upload.wikimedia.org","thumb.wikimedia.org").contains(host.toLowerCase(Locale.ROOT))
        && uri.getPath()!=null && uri.getPath().startsWith("/wikipedia/commons/");
  }

  private static boolean allowedRequestUri(URI uri) {
    if(allowedImageUri(uri))return true;
    return uri!=null && "https".equalsIgnoreCase(uri.getScheme()) && uri.getUserInfo()==null && uri.getPort()==-1
        && "commons.wikimedia.org".equalsIgnoreCase(uri.getHost()) && "/w/api.php".equals(uri.getPath());
  }

  private static boolean publicDns(String host) {
    try {
      for(InetAddress ip:InetAddress.getAllByName(host))
        if(ip.isAnyLocalAddress() || ip.isLoopbackAddress() || ip.isLinkLocalAddress()
            || ip.isSiteLocalAddress() || ip.isMulticastAddress())return false;
      return true;
    } catch(Exception ex) {return false;}
  }

  private static boolean allowedLicense(String name,String url,String copyrighted) {
    String normalized=name.toUpperCase(Locale.ROOT);
    if(normalized.equals("PUBLIC DOMAIN") && "FALSE".equalsIgnoreCase(copyrighted))
      return url.isBlank() || safeLicenseUrl(url);
    if (!(normalized.matches("CC BY(?:-SA)? [1-4]\\.0") || normalized.equals("CC0 1.0")
        || normalized.equals("CC0"))) return false;
    return safeLicenseUrl(url);
  }

  private static boolean safeLicenseUrl(String url) {
    try {
      URI uri=URI.create(url);
      return ("https".equals(uri.getScheme()) || "http".equals(uri.getScheme()))
          && ("creativecommons.org".equalsIgnoreCase(uri.getHost())
          || "commons.wikimedia.org".equalsIgnoreCase(uri.getHost()));
    } catch(Exception ex) {return false;}
  }

  private static boolean sameFile(String source,String original) {
    try {return URI.create(source).getPath().equals(URI.create(original).getPath());}
    catch(Exception ex) {return false;}
  }
  private static boolean signature(byte[] bytes,String mime) {
    if(bytes.length<12)return false;
    if(mime.equals("image/webp"))
      return bytes[0]=='R' && bytes[1]=='I' && bytes[2]=='F' && bytes[3]=='F'
          && bytes[8]=='W' && bytes[9]=='E' && bytes[10]=='B' && bytes[11]=='P';
    if(!(mime.equals("image/jpeg") && bytes[0]==(byte)0xff && bytes[1]==(byte)0xd8
        || mime.equals("image/png") && bytes[0]==(byte)0x89 && bytes[1]==0x50))return false;
    try {return ImageIO.read(new ByteArrayInputStream(bytes))!=null;}
    catch(Exception ex) {return false;}
  }
  private static String plain(String html) {
    return html.replaceAll("<[^>]*>"," ").replace("&amp;","&").replace("&quot;","\"")
        .replace("&#39;","'").replaceAll("\\s+"," ").strip();
  }
  private static String hex(byte[] bytes) {return HexFormat.of().formatHex(bytes);}
}
