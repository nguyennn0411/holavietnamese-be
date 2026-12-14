/**
 * Xử lý media của gói khóa học (ảnh Wikimedia, audio) trước khi nhập.
 */
package com.sep490.backend.modules.learning.importing.service;

import java.io.*;
import java.net.*;
import java.net.http.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.*;
import java.util.regex.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Validates package references and materializes licensed photos into a persistent media cache. */
@Component
public class CoursePackageMediaProcessor {
  private static final Logger log=LoggerFactory.getLogger(CoursePackageMediaProcessor.class);
  private static final Pattern URL = Pattern.compile("https://[^\\\"\\s,}]+|/media/[A-Za-z0-9_./-]+");
  private static final long MAX_IMAGE = 8L * 1024 * 1024;
  @Value("${app.course-packages.media-cache:course-package-media-cache}") private Path cache;
  private final WikimediaPhotoResolver resolver;
  private final ObjectMapper json;
  private final ContentStore db;

  public CoursePackageMediaProcessor(WikimediaPhotoResolver resolver,ObjectMapper json,ContentStore db) {
    this.resolver=resolver;this.json=json;this.db=db;
  }

  /** Kết quả xử lý một media. */
  public record MediaResult(String sourceUrl,WikimediaPhotoResolver.Resolution resolution) {}
  /** Workbook đã chuẩn bị kèm danh sách media. */
  public record Prepared(byte[] workbook,List<MediaResult> media) {
    public boolean pending() {return media.stream().anyMatch(m->!"RESOLVED".equals(m.resolution().status()));}
  }

  /** Chuẩn bị gói. */
  public Prepared prepare(Path packageDir, byte[] bytes) throws Exception {
    Path media = packageDir.resolve("media").toRealPath();
    for (String name:List.of("sources.csv","videos.csv","activity_media_mapping.csv","question_media_mapping.csv","validation.json"))
      if (!Files.isRegularFile(media.resolve(name))) throw new IllegalStateException("Missing media manifest: "+name);
    json.readTree(Files.readAllBytes(media.resolve("validation.json")));
    Map<String, Source> sources = sources(media.resolve("sources.csv"));
    validateMappings(media, bytes);
    Map<String,WikimediaPhotoResolver.Resolution> cached=resolvedCache(packageDir.getFileName().toString());
    int downloadsBefore=resolver.downloadedCount();
    Map<String,WikimediaPhotoResolver.Resolution> resolutions=new LinkedHashMap<>();
    try (var workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes)); var out = new ByteArrayOutputStream()) {
      Sheet activities = workbook.getSheet("ACTIVITIES");
      if (activities != null) resolveMediaFiles(activities, media);
      Sheet course=workbook.getSheet("COURSE");
      for(int i=1;i<=course.getLastRowNum();i++) {
        Row row=course.getRow(i);if(row==null)continue;
        Cell cover=row.getCell(10);if(cover!=null && cover.getCellType()==CellType.STRING)
          cover.setCellValue(resolveImage(cover.getStringCellValue(),media,sources,cached,resolutions));
      }
      Sheet questions=workbook.getSheet("QUESTIONS");
      for(int i=1;i<=questions.getLastRowNum();i++) {
        Row row=questions.getRow(i);if(row==null)continue;
        Cell image=row.getCell(12);if(image!=null && image.getCellType()==CellType.STRING)
          image.setCellValue(resolveImage(image.getStringCellValue(),media,sources,cached,resolutions));
        Cell options=row.getCell(9);if(options!=null && options.getCellType()==CellType.STRING) {
          JsonNode node=json.readTree(options.getStringCellValue());
          resolveNestedImages(node,media,sources,cached,resolutions);
          options.setCellValue(json.writeValueAsString(node));
        }
      }
      for(int i=1;i<=activities.getLastRowNum();i++) {
        Row row=activities.getRow(i);if(row==null)continue;
        Cell content=row.getCell(6);if(content==null||content.getCellType()!=CellType.STRING)continue;
        ObjectNode node=(ObjectNode)json.readTree(content.getStringCellValue());
        boolean pending=resolveNestedImages(node,media,sources,cached,resolutions);
        if(pending)node.put("pendingMedia",true);else node.remove("pendingMedia");
        content.setCellValue(json.writeValueAsString(node));
      }
      workbook.write(out);
      long resolved=resolutions.values().stream().filter(r->"RESOLVED".equals(r.status())).count();
      long pending=resolutions.size()-resolved;
      log.info("Course package media {}: sources={}, cached={}, downloaded={}, resolved={}, pending={}",
          packageDir.getFileName(),sources.values().stream().filter(s->"REAL_PHOTO".equals(s.type())).count(),
          cached.size(),resolver.downloadedCount()-downloadsBefore,resolved,pending);
      for(var entry:resolutions.entrySet())if(!"RESOLVED".equals(entry.getValue().status())) {
        Source source=sources.get(entry.getKey());
        log.warn("Course package media pending: key={}, url={}, reason={}",
            source==null?"local-or-unknown":source.mediaKey(),entry.getKey(),entry.getValue().error());
      }
      return new Prepared(out.toByteArray(),resolutions.entrySet().stream()
          .map(e->new MediaResult(e.getKey(),e.getValue())).toList());
    }
  }

  private Map<String,WikimediaPhotoResolver.Resolution> resolvedCache(String packageName) {
    Map<String,WikimediaPhotoResolver.Resolution> cached=new HashMap<>();
    for(var row:db.rows("SELECT source_url,resolved_url,source_page,author,license_name,license_url FROM course_package_media WHERE package_name=? AND status='RESOLVED'",packageName)) {
      String runtime=(String)row.get("resolvedUrl");
      if(runtime==null||!runtime.startsWith("/media/package-cache/"))continue;
      Path file=cache.resolve(runtime.substring("/media/package-cache/".length())).normalize();
      if(file.startsWith(cache.normalize())&&validCachedFile(file))
        cached.put((String)row.get("sourceUrl"),new WikimediaPhotoResolver.Resolution("RESOLVED",runtime,
            (String)row.get("sourcePage"),(String)row.get("author"),(String)row.get("licenseName"),
            (String)row.get("licenseUrl"),null));
    }
    return cached;
  }

  private boolean validCachedFile(Path file) {
    try {
      if(!Files.isRegularFile(file) || Files.size(file)<12 || Files.size(file)>MAX_IMAGE)return false;
      byte[] head=new byte[12];
      try(var in=Files.newInputStream(file)) {if(in.read(head)<12)return false;}
      return head[0]==(byte)0xff&&head[1]==(byte)0xd8
          || head[0]==(byte)0x89&&head[1]==0x50
          || head[0]=='R'&&head[1]=='I'&&head[2]=='F'&&head[3]=='F'
              && head[8]=='W'&&head[9]=='E'&&head[10]=='B'&&head[11]=='P';
    } catch(Exception ex) {return false;}
  }

  private String resolveImage(String reference,Path media,Map<String,Source> sources,
      Map<String,WikimediaPhotoResolver.Resolution> cached,
      Map<String,WikimediaPhotoResolver.Resolution> resolutions) {
    if(reference==null||reference.isBlank())return "";
    if(reference.startsWith("/media/")) {
      try {return local(media,reference);}
      catch(Exception ex) {
        resolutions.putIfAbsent(reference,WikimediaPhotoResolver.Resolution.pending(null,ex.getMessage()));
        return "";
      }
    }
    Source source=sources.get(reference);
    var resolution=resolutions.computeIfAbsent(reference,
        url->cached.containsKey(url)?cached.get(url)
            :source==null?WikimediaPhotoResolver.Resolution.pending(null,"Source absent from sources.csv")
                :resolver.resolve(url,source.sourcePage()));
    return "RESOLVED".equals(resolution.status())?resolution.resolvedUrl():"";
  }

  private boolean resolveNestedImages(JsonNode node,Path media,Map<String,Source> sources,
      Map<String,WikimediaPhotoResolver.Resolution> cached,
      Map<String,WikimediaPhotoResolver.Resolution> resolutions) {
    boolean pending=false;
    if(node instanceof ObjectNode object) {
      if(object.path("illustrations") instanceof ArrayNode illustrations) {
        ArrayNode unique=json.createArrayNode();Set<String> seen=new HashSet<>();
        for(JsonNode item:illustrations) {
          String reference=item.path("imageUrl").asText("");
          if(reference.isBlank()||seen.add(reference))unique.add(item);
        }
        object.set("illustrations",unique);
      }
      if(object.path("imageUrl").isTextual()) {
        String original=object.path("imageUrl").asText();
        String resolved=resolveImage(original,media,sources,cached,resolutions);
        object.put("imageUrl",resolved);pending|=!original.isBlank()&&resolved.isBlank();
      }
      for(var field=object.fields();field.hasNext();) {
        var entry=field.next();if(!entry.getKey().equals("imageUrl"))
          pending|=resolveNestedImages(entry.getValue(),media,sources,cached,resolutions);
      }
    } else if(node instanceof ArrayNode array) for(JsonNode item:array)
      pending|=resolveNestedImages(item,media,sources,cached,resolutions);
    return pending;
  }

  private void resolveMediaFiles(Sheet sheet, Path media) throws Exception {
    Row header = sheet.getRow(0);
    Map<String,Integer> columns = new HashMap<>();
    for (Cell cell : header) columns.put(cell.getStringCellValue(), cell.getColumnIndex());
    for (int i=1;i<=sheet.getLastRowNum();i++) {
      Row row=sheet.getRow(i); if (row==null) continue;
      Cell pending=row.getCell(columns.get("mediaFile"));
      if (pending==null || pending.getStringCellValue().isBlank()) continue;
      String name=pending.getStringCellValue();
      String reference=name.startsWith("/media/")?name:"/media/"+name.replace('\\','/');
      local(media,reference);
      String type=row.getCell(columns.get("activityType")).getStringCellValue();
      String key=switch(type) {case "IMAGE" -> "imageUrl"; case "VIDEO" -> "videoUrl"; case "AUDIO" -> "audioUrl"; default -> throw new IllegalStateException("Unsupported mediaFile activity type: "+type);};
      Cell content=row.getCell(columns.get("contentJson"));
      var json=new com.fasterxml.jackson.databind.ObjectMapper();
      var node=(com.fasterxml.jackson.databind.node.ObjectNode)json.readTree(content.getStringCellValue());
      node.put(key,reference);
      content.setCellValue(json.writeValueAsString(node));
      pending.setCellValue("");
    }
  }

  private String local(Path media, String reference) throws Exception {
    Path target = media.resolve(reference.substring("/media/".length())).normalize();
    if (!target.startsWith(media) || !Files.isRegularFile(target) || !target.toRealPath().startsWith(media))
      throw new IllegalStateException("Missing local media: " + reference);
    byte[] head = new byte[12];
    try (var in = Files.newInputStream(target)) {if (in.read(head)<12) throw new IllegalStateException("Truncated WebP");}
    if (Files.size(target) > MAX_IMAGE || !(head[0]=='R' && head[1]=='I' && head[2]=='F' && head[3]=='F'
        && head[8]=='W' && head[9]=='E' && head[10]=='B' && head[11]=='P'))
      throw new IllegalStateException("Invalid local WebP: " + reference);
    return reference;
  }

  private Map<String, Source> sources(Path path) throws Exception {
    Map<String, Source> result = new HashMap<>();
    try (var reader=csvReader(path); var csv=CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).get().parse(reader)) {
      for (var row:csv) result.put(row.get("sourceUrl"),new Source(row.get("mediaKey"),row.get("type"),row.get("author"),row.get("license"),row.get("status"),row.get("sourcePage")));
    }
    return result;
  }

  private void validateMappings(Path media, byte[] bytes) throws Exception {
    try (var workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
      Map<String,List<Map<String,String>>> activities = new HashMap<>();
      for (var row:rows(workbook.getSheet("ACTIVITIES")))
        activities.computeIfAbsent(row.get("lessonKey"), ignored->new ArrayList<>()).add(row);
      Map<String,Map<String,String>> questions = new HashMap<>();
      for (var row:rows(workbook.getSheet("QUESTIONS"))) questions.put(row.get("quizKey")+"/"+row.get("questionKey"),row);
      for (String mappingName:List.of("activity_media_mapping.csv","activity_media_paths.csv")) {
       if (!Files.isRegularFile(media.resolve(mappingName))) continue;
       try (var reader=csvReader(media.resolve(mappingName)); var csv=CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).get().parse(reader)) {
        for (var row:csv) {
          int order=Integer.parseInt(row.get("activityOrder").substring(1));
          var list=activities.getOrDefault(row.get("lessonKey"),List.of());
          if (order<1 || order>list.size() || !list.get(order-1).get("activityType").equals(row.get("activityType"))
              || !list.get(order-1).get("contentJson").contains(row.get("url")))
            throw new IllegalStateException("Activity mapping mismatch: "+row.get("lessonKey")+"/"+row.get("activityOrder"));
        }
      }
      }
      Path courseMapping=media.resolve("course_media_mapping.csv");
      if (Files.isRegularFile(courseMapping))
        try (var reader=csvReader(courseMapping); var csv=CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).get().parse(reader)) {
          var course=rows(workbook.getSheet("COURSE")).getFirst();
          for (var row:csv) if (!row.get("courseCode").equals(course.get("code"))
              || !row.get("field").equals("coverUrl") || !row.get("url").equals(course.get("coverUrl")))
            throw new IllegalStateException("Course cover mapping mismatch: "+row.get("courseCode"));
        }
      try (var reader=csvReader(media.resolve("question_media_mapping.csv")); var csv=CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).get().parse(reader)) {
        for (var row:csv) {
          var question=questions.get(row.get("quizKey")+"/"+row.get("questionKey"));
          if (question==null || !(question.get("imageUrl").contains(row.get("url")) || question.get("optionsJson").contains(row.get("url"))))
            throw new IllegalStateException("Question mapping mismatch: "+row.get("questionKey"));
        }
      }
      try (var reader=csvReader(media.resolve("videos.csv")); var csv=CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).get().parse(reader)) {
        for (var row:csv) if (row.get("watchUrl").isBlank() || row.get("embedUrl").isBlank())
          throw new IllegalStateException("Incomplete video reference: "+row.get("lessonKey"));
      }
    }
  }

  private Reader csvReader(Path path) throws IOException {
    return new StringReader(Files.readString(path).replaceFirst("^\\uFEFF", ""));
  }

  private List<Map<String,String>> rows(Sheet sheet) {
    if (sheet==null) throw new IllegalStateException("Missing workbook sheet");
    List<String> headers=new ArrayList<>(); for (Cell cell:sheet.getRow(0)) headers.add(cell.getStringCellValue());
    List<Map<String,String>> rows=new ArrayList<>();
    for (int i=1;i<=sheet.getLastRowNum();i++) {
      Row source=sheet.getRow(i); if(source==null)continue;
      Map<String,String> row=new HashMap<>();
      for(int c=0;c<headers.size();c++) {
        Cell cell=source.getCell(c);
        row.put(headers.get(c),cell==null?"":new DataFormatter().formatCellValue(cell));
      }
      rows.add(row);
    }
    return rows;
  }

  private record Source(String mediaKey,String type,String author,String license,String status,String sourcePage) {}
}
