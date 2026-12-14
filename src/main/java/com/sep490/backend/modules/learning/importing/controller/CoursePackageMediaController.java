/**
 * Phục vụ file media của gói khóa học (ảnh, audio) từ thư mục cục bộ.
 */
package com.sep490.backend.modules.learning.importing.controller;

import jakarta.servlet.http.HttpServletRequest;
import java.nio.file.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

/** Serves packaged illustrations at the existing /media URLs. */
@RestController
public class CoursePackageMediaController {
  @Value("${app.course-packages.path:course-packages}") private Path root;
  @Value("${app.course-packages.media-cache:course-package-media-cache}") private Path cache;

  /** Trả file media. */
  @GetMapping("/media/**")
  public ResponseEntity<FileSystemResource> media(HttpServletRequest request) throws Exception {
    String relative = request.getRequestURI().substring("/media/".length());
    if (!relative.matches("[A-Za-z0-9_./-]+") || relative.contains("..")) return ResponseEntity.badRequest().build();
    if (relative.startsWith("package-cache/")) {
      Path base = cache.toAbsolutePath().normalize();
      Path file = base.resolve(relative.substring("package-cache/".length())).normalize();
      if (!file.startsWith(base) || !Files.isRegularFile(file)) return ResponseEntity.notFound().build();
      byte[] head = new byte[12];
      try (var in = Files.newInputStream(file)) { if (in.read(head) < 12) return ResponseEntity.notFound().build(); }
      String mime = head[0] == (byte)0xff && head[1] == (byte)0xd8 ? "image/jpeg"
          : head[0] == (byte)0x89 && head[1] == 0x50 ? "image/png"
          : head[0] == 'R' && head[1] == 'I' && head[2] == 'F' && head[3] == 'F' ? "image/webp" : null;
      if (mime == null) return ResponseEntity.notFound().build();
      return ResponseEntity.ok().contentType(MediaType.parseMediaType(mime))
          .cacheControl(CacheControl.maxAge(java.time.Duration.ofDays(7))).body(new FileSystemResource(file));
    }
    if (!Files.isDirectory(root)) return ResponseEntity.notFound().build();
    try (var packages = Files.list(root)) {
      for (Path dir : packages.filter(Files::isDirectory).toList()) {
        Path base = dir.resolve("media").toRealPath();
        Path file = base.resolve(relative).normalize();
        if (!file.startsWith(base) || !Files.isRegularFile(file) || !file.toRealPath().startsWith(base)) continue;
        String mime = file.getFileName().toString().toLowerCase().endsWith(".webp") ? "image/webp" : Files.probeContentType(file);
        if (!"image/webp".equals(mime) && !"image/jpeg".equals(mime) && !"image/png".equals(mime)) continue;
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(mime))
            .cacheControl(CacheControl.maxAge(java.time.Duration.ofDays(7)))
            .body(new FileSystemResource(file));
      }
    }
    return ResponseEntity.notFound().build();
  }
}
