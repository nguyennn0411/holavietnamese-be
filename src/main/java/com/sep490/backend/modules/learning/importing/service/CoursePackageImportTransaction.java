package com.sep490.backend.modules.learning.importing.service;

import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Các bước nhập gói khóa học trong giao dịch CSDL.
 */
@Service
@RequiredArgsConstructor
public class CoursePackageImportTransaction {
  private final CourseWorkbookService workbooks;
  private final ContentStore db;
  private final CoursePackageEntityMap entityMap;
  private final CoursePackageIdentityMigration identityMigration;
  private final CoursePackageDraftUpdater updater;
  private final CoursePackageMediaRepair repair;
  private final CoursePackagePublisher publisher;

  /** Nhập thành bản nháp. */
  @Transactional
  public long importDraft(String name, String checksum, CoursePackageMediaProcessor.Prepared prepared, String filename, long author) throws Exception {
    return importPackage(name, checksum, prepared, filename, author, false);
  }

  /** Nhập gói. */
  @Transactional
  public long importPackage(String name, String checksum, CoursePackageMediaProcessor.Prepared prepared, String filename, long author, boolean autoPublish) throws Exception {
    var result = workbooks.importDraft(prepared.workbook(), filename, author);
    long courseId = ((Number) result.get("courseId")).longValue();
    entityMap.captureNew(name, courseId, prepared.workbook());
    recordMedia(name, prepared);
    String status = finalizePublication(name, courseId, prepared, autoPublish);
    db.update("INSERT INTO course_package_imports(package_name,checksum,course_id,status) VALUES(?,?,?,?)",
        name, checksum, courseId, status);
    return courseId;
  }

  /** Nhận khóa học có sẵn và đồng bộ. */
  @Transactional
  public void adoptAndSync(String name, String checksum, long courseId, CoursePackageMediaProcessor.Prepared prepared, long author, boolean autoPublish) throws Exception {
    entityMap.bootstrapExisting(name, courseId, prepared.workbook());
    identityMigration.apply(name, courseId, prepared.workbook());
    updater.update(name, courseId, prepared.workbook(), author);
    recordMedia(name, prepared);
    String status = finalizePublication(name, courseId, prepared, autoPublish);
    db.update(
        "INSERT INTO course_package_imports(package_name,checksum,course_id,status) VALUES(?,?,?,?)"
            + " ON DUPLICATE KEY UPDATE checksum=VALUES(checksum),course_id=VALUES(course_id),status=VALUES(status),imported_at=CURRENT_TIMESTAMP",
        name, checksum, courseId, status);
  }

  /** Ghi thông tin media. */
  public void recordMedia(String name, CoursePackageMediaProcessor.Prepared prepared) {
    var current = new java.util.HashSet<String>();
    for (var item : prepared.media()) {
      String hash = java.util.HexFormat.of().formatHex(sha(item.sourceUrl()));
      current.add(hash);
      var resolution = item.resolution();
      db.update("INSERT INTO course_package_media(package_name,source_url,source_hash,status,resolved_url,source_page,author,license_name,license_url,error_message,attempts,last_attempt_at)"
          + " VALUES(?,?,?,?,?,?,?,?,?,?,1,CURRENT_TIMESTAMP) ON DUPLICATE KEY UPDATE"
          + " status=VALUES(status),resolved_url=VALUES(resolved_url),source_page=VALUES(source_page),"
          + " author=VALUES(author),license_name=VALUES(license_name),license_url=VALUES(license_url),"
          + " error_message=VALUES(error_message),attempts=attempts+1,last_attempt_at=CURRENT_TIMESTAMP",
          name, item.sourceUrl(), hash, resolution.status(), resolution.resolvedUrl(), resolution.sourcePage(),
          resolution.author(), resolution.licenseName(), resolution.licenseUrl(), resolution.error());
    }
    for (var previous : db.rows("SELECT source_hash FROM course_package_media WHERE package_name=?", name)) {
      String hash = (String) previous.get("sourceHash");
      if (!current.contains(hash))
        db.update("UPDATE course_package_media SET status='SUPERSEDED' WHERE package_name=? AND source_hash=?", name, hash);
    }
  }

  /** Cập nhật bản nháp. */
  @Transactional
  public void updateDraft(String name, String checksum, long courseId, CoursePackageMediaProcessor.Prepared prepared, long author) throws Exception {
    updateCourse(name, checksum, courseId, prepared, author, false);
  }

  /** Cập nhật khóa học. */
  @Transactional
  public void updateCourse(String name, String checksum, long courseId, CoursePackageMediaProcessor.Prepared prepared, long author, boolean autoPublish) throws Exception {
    entityMap.bootstrapExisting(name, courseId, prepared.workbook());
    identityMigration.apply(name, courseId, prepared.workbook());
    updater.update(name, courseId, prepared.workbook(), author);
    recordMedia(name, prepared);
    String status = finalizePublication(name, courseId, prepared, autoPublish);
    db.update("UPDATE course_package_imports SET checksum=?,status=?,imported_at=CURRENT_TIMESTAMP WHERE package_name=? AND course_id=?",
        checksum, status, name, courseId);
  }

  /** Sửa media còn chờ. */
  @Transactional
  public int repairPending(String name, long courseId, CoursePackageMediaProcessor.Prepared prepared) throws Exception {
    return repairAndPublish(name, courseId, prepared, false);
  }

  /** Sửa media rồi xuất bản. */
  @Transactional
  public int repairAndPublish(String name, long courseId, CoursePackageMediaProcessor.Prepared prepared, boolean autoPublish) throws Exception {
    entityMap.bootstrapExisting(name, courseId, prepared.workbook());
    int updated = repair.repair(name, courseId, prepared.workbook());
    recordMedia(name, prepared);
    String status = finalizePublication(name, courseId, prepared, autoPublish);
    db.update("UPDATE course_package_imports SET status=?,imported_at=CURRENT_TIMESTAMP WHERE package_name=? AND course_id=?",
        status, name, courseId);
    return updated;
  }

  private String finalizePublication(String name, long courseId, CoursePackageMediaProcessor.Prepared prepared, boolean autoPublish) throws Exception {
    boolean published = true;
    if (autoPublish) {
      published = publisher.publishIfEligible(name, courseId, prepared.workbook()).published();
    }
    if (prepared.pending()) return "MEDIA_PENDING";
    if (autoPublish && !published) return "PUBLISH_PENDING";
    return "COMPLETE";
  }

  private byte[] sha(String value) {
    try { return java.security.MessageDigest.getInstance("SHA-256").digest(value.getBytes(java.nio.charset.StandardCharsets.UTF_8)); }
    catch (Exception ex) { throw new IllegalStateException(ex); }
  }
}
