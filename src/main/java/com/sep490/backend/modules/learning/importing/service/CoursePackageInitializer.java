package com.sep490.backend.modules.learning.importing.service;

import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.io.ByteArrayInputStream;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** Synchronizes trusted server-side course packages on startup through the Course Studio workbook pipeline. */
@Component
@Order(20)
@RequiredArgsConstructor
public class CoursePackageInitializer implements ApplicationRunner {
  private static final Logger log = LoggerFactory.getLogger(CoursePackageInitializer.class);
  private final CourseWorkbookService workbooks;
  private final CoursePackageImportTransaction transaction;
  private final CoursePackageMediaProcessor mediaProcessor;
  private final ContentStore db;

  @Value("${app.course-packages.path:course-packages}") private Path root;
  @Value("${app.course-packages.author-email:content@holavietnamese.com}") private String authorEmail;
  @Value("${app.course-packages.enabled:true}") private boolean enabled;
  @Value("${app.course-packages.auto-publish:true}") private boolean autoPublish;

  @Override public void run(ApplicationArguments args) throws Exception {
    if (!enabled || !Files.isDirectory(root)) return;
    try (Stream<Path> dirs = Files.list(root)) {
      for (Path dir : dirs.filter(Files::isDirectory).sorted().toList()) {
        try { importPackage(dir); }
        catch (Exception ex) { log.error("Course package {} failed: {}", dir, ex.getMessage(), ex); }
      }
    }
  }

  private void importPackage(Path dir) throws Exception {
    List<Path> books;
    try (Stream<Path> files = Files.list(dir)) {
      books = files.filter(p -> p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".xlsx")).toList();
    }
    if (books.size() != 1) throw new IllegalStateException("Expected exactly one root workbook");
    Path book = books.getFirst();
    byte[] bytes = Files.readAllBytes(book);
    String checksum = checksum(dir);
    String name = dir.getFileName().toString();
    var previous = db.rows("SELECT checksum,status,course_id FROM course_package_imports WHERE package_name=?", name);
    String code = courseCode(bytes);

    if (!previous.isEmpty() && checksum.equals(previous.getFirst().get("checksum"))
        && "COMPLETE".equals(previous.getFirst().get("status"))) {
      long existingId = ((Number) previous.getFirst().get("courseId")).longValue();
      if (!autoPublish || isFullyPublished(existingId)) {
        log.info("Course package {} unchanged; skipped", name);
        return;
      }
    }

    Long existingUntrackedCourseId = null;
    if (previous.isEmpty()) {
      var byCode = db.rows("SELECT id FROM courses WHERE code=? LIMIT 1", code);
      if (!byCode.isEmpty()) {
        existingUntrackedCourseId = ((Number) byCode.getFirst().get("id")).longValue();
      }
    }

    var authors = db.rows("SELECT id FROM users WHERE email=? AND role IN ('ADMIN','CONTENT_CREATOR') AND enabled=true", authorEmail);
    if (authors.size() != 1) throw new IllegalStateException("Configured trusted author unavailable: " + authorEmail);
    boolean isUpdate = !previous.isEmpty() || existingUntrackedCourseId != null;
    var report = isUpdate
        ? workbooks.validateForUpdate(bytes, book.getFileName().toString())
        : workbooks.validate(bytes, book.getFileName().toString());
    if (!Boolean.TRUE.equals(report.get("valid"))) throw new IllegalStateException("Workbook invalid: " + report.get("errors"));

    // Package media is validated before the workbook transaction; failed packages remain retryable.
    var prepared = mediaProcessor.prepare(dir, bytes);
    long author = ((Number) authors.getFirst().get("id")).longValue();

    if (previous.isEmpty() && existingUntrackedCourseId == null) {
      long courseId = autoPublish
          ? transaction.importPackage(name, checksum, prepared, book.getFileName().toString(), author, true)
          : transaction.importDraft(name, checksum, prepared, book.getFileName().toString(), author);
      log.info("Course package {} imported as course {} (autoPublish={})", name, courseId, autoPublish);
    } else if (existingUntrackedCourseId != null) {
      transaction.adoptAndSync(name, checksum, existingUntrackedCourseId, prepared, author, autoPublish);
      log.info("Course package {} adopted and synchronized existing course {} (autoPublish={})", name, existingUntrackedCourseId, autoPublish);
    } else if (checksum.equals(previous.getFirst().get("checksum"))) {
      long courseId = ((Number) previous.getFirst().get("courseId")).longValue();
      int repaired = autoPublish
          ? transaction.repairAndPublish(name, courseId, prepared, true)
          : transaction.repairPending(name, courseId, prepared);
      log.info("Course package {} media/publish retry: updated {} database references (autoPublish={})", name, repaired, autoPublish);
    } else {
      long courseId = ((Number) previous.getFirst().get("courseId")).longValue();
      if (autoPublish) {
        transaction.updateCourse(name, checksum, courseId, prepared, author, true);
      } else {
        transaction.updateDraft(name, checksum, courseId, prepared, author);
      }
      log.info("Course package {} synchronized course {} (autoPublish={})", name, courseId, autoPublish);
    }
  }

  private boolean isFullyPublished(long courseId) {
    var rows = db.rows("SELECT status FROM courses WHERE id=?", courseId);
    if (rows.isEmpty() || !"PUBLISHED".equals(rows.getFirst().get("status"))) {
      return false;
    }
    return db.count("SELECT count(*) FROM lessons WHERE course_id=? AND publication_status<>'ARCHIVED' AND (publication_status<>'PUBLISHED' OR published=false)", courseId) == 0
        && db.count("SELECT count(*) FROM quizzes WHERE course_id=? AND status<>'ARCHIVED' AND status<>'PUBLISHED'", courseId) == 0;
  }

  private static String courseCode(byte[] bytes) throws Exception {
    try (var workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
      Sheet sheet = workbook.getSheet("COURSE");
      if (sheet == null || sheet.getRow(1) == null) throw new IllegalStateException("Missing COURSE row");
      return sheet.getRow(1).getCell(0).getStringCellValue().strip();
    }
  }

  private static String checksum(Path dir) throws Exception {
    MessageDigest digest = MessageDigest.getInstance("SHA-256");
    try (Stream<Path> files = Files.walk(dir)) {
      for (Path file : files.filter(Files::isRegularFile).sorted().toList()) {
        digest.update(dir.relativize(file).toString().replace('\\', '/').getBytes(java.nio.charset.StandardCharsets.UTF_8));
        try (var in = Files.newInputStream(file)) {
          byte[] buffer = new byte[8192]; int count;
          while ((count = in.read(buffer)) != -1) digest.update(buffer, 0, count);
        }
      }
    }
    return HexFormat.of().formatHex(digest.digest());
  }
}
