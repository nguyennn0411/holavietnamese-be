package com.sep490.backend.modules.learning.importing.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.nio.file.*;
import java.util.*;
import org.apache.commons.csv.CSVFormat;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Kiểm thử đồng bộ danh tính activity từ manifest khi cập nhật gói khóa học.
 * Loại kiểm thử: Unit Test; bao gồm giữ ID cũ, từ chối ánh xạ sai và sửa phát âm.
 */
class CoursePackageIdentityMigrationTests {
  private static final Path ROOT = Path.of("course-packages");
  private static final String NAME = "A1_2_Thoi_gian_cuoc_hen_va_gia_dinh";

  // Trường hợp: Manifest bổ sung chỉ ra vị trí activity cũ và mới đã được xác thực.
  // Mong đợi: Đổi khóa ánh xạ cho hơn 40 activity, giữ nguyên ID thực thể.
  @Test void supplementalManifestsRekeyVerifiedLegacyActivitiesAndPreserveIds() throws Exception {
    var db = mock(ContentStore.class);
    var identities = mock(CoursePackageEntityMap.class);
    var migration = new CoursePackageIdentityMigration(db, identities, new ObjectMapper());
    ReflectionTestUtils.setField(migration, "root", ROOT);
    var workbook = Files.readAllBytes(ROOT.resolve(NAME).resolve(NAME + ".xlsx"));
    var book = CoursePackageWorkbookRows.read(workbook, new ObjectMapper());
    Map<String,String> codes = new HashMap<>();
    for (var lesson : book.rows("LESSONS")) codes.put(lesson.get("lessonKey"), lesson.get("code"));
    Map<String,CoursePackageEntityMap.Entity> existing = new HashMap<>();
    int reused = 0;
    String content = Files.readString(ROOT.resolve(NAME).resolve("media/activity_identity_migration.csv"));
    if (content.startsWith("\uFEFF")) content = content.substring(1);
    try (var reader = new java.io.StringReader(content);
        var records = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).get().parse(reader)) {
      for (var row : records) {
        if (row.get("previousActivityOrder").isBlank() || row.get("newActivityOrder").isBlank()) continue;
        long id = ++reused;
        int oldPosition = Integer.parseInt(row.get("previousActivityOrder").substring(1));
        when(db.rows(contains("FROM lesson_activities a JOIN lessons l"), eq(42L),
            eq(codes.get(row.get("lessonKey"))), eq(oldPosition)))
            .thenReturn(List.of(Map.of("id", id, "activityType", row.get("activityType"), "titleVi", row.get("titleVi"))));
        existing.put("old-" + id, new CoursePackageEntityMap.Entity(id, null));
      }
    }
    when(identities.entities(NAME, "ACTIVITY")).thenReturn(existing);
    when(db.update(startsWith("UPDATE course_package_entities SET entity_key="), any(), any(), any(), any(), any()))
        .thenReturn(1);
    migration.apply(NAME, 42L, workbook);
    verify(db, times(reused)).update(startsWith("UPDATE course_package_entities SET entity_key="),
        any(), any(), eq(NAME), any(), any());
    assertTrue(reused > 40);
  }

  // Trường hợp: Activity cũ trong database khác loại hoặc tiêu đề so với manifest.
  // Mong đợi: Ném IllegalStateException và không cập nhật ánh xạ.
  @Test void mismatchedLegacyActivityCannotBeSilentlyRemapped() throws Exception {
    var db = mock(ContentStore.class);
    var identities = mock(CoursePackageEntityMap.class);
    var migration = new CoursePackageIdentityMigration(db, identities, new ObjectMapper());
    ReflectionTestUtils.setField(migration, "root", ROOT);
    var workbook = Files.readAllBytes(ROOT.resolve(NAME).resolve(NAME + ".xlsx"));
    when(identities.entities(NAME, "ACTIVITY")).thenReturn(Map.of("old", new CoursePackageEntityMap.Entity(1L, null)));
    when(db.rows(contains("FROM lesson_activities a JOIN lessons l"), eq(42L), anyString(), anyInt()))
        .thenReturn(List.of(Map.of("id", 1L, "activityType", "VIDEO", "titleVi", "wrong")));
    assertThrows(IllegalStateException.class, () -> migration.apply(NAME, 42L, workbook));
    verify(db, never()).update(anyString(), any(), any(), any(), any(), any());
  }

  private static final String OTHER = "A1_1_Gap_go_va_gioi_thieu_ban_than";

  /** Runs a package whose stored vocabulary activity differs from the workbook as edited by the caller. */
  private ContentStore syncAfterEdit(java.util.function.UnaryOperator<String> storedContent) throws Exception {
    var json = new ObjectMapper();
    var db = mock(ContentStore.class);
    var identities = mock(CoursePackageEntityMap.class);
    var migration = new CoursePackageIdentityMigration(db, identities, json);
    ReflectionTestUtils.setField(migration, "root", ROOT);
    var workbook = Files.readAllBytes(ROOT.resolve(OTHER).resolve(OTHER + ".xlsx"));
    var book = CoursePackageWorkbookRows.read(workbook, json);
    Map<String,CoursePackageEntityMap.Entity> activities = new HashMap<>();
    boolean edited = false;
    long id = 0;
    for (var row : book.rows("ACTIVITIES")) {
      id++;
      if (!edited && row.get("contentJson").contains("\"pronunciation\"")) {
        edited = true;
        activities.put("old-key", new CoursePackageEntityMap.Entity(id, null));
        when(identities.entities(OTHER, "LESSON"))
            .thenReturn(Map.of(row.get("lessonKey"), new CoursePackageEntityMap.Entity(7L, null)));
        when(db.rows(contains("FROM lesson_activities WHERE id=?"), eq(id))).thenReturn(List.of(Map.of(
            "lessonId", 7L, "activityType", row.get("activityType"), "contentJson", storedContent.apply(row.get("contentJson")))));
      } else activities.put(book.activityKey(row), new CoursePackageEntityMap.Entity(id, null));
    }
    assertTrue(edited);
    when(identities.entities(OTHER, "ACTIVITY")).thenReturn(activities);
    migration.apply(OTHER, 42L, workbook);
    return db;
  }

  // Trường hợp: Nội dung cũ chỉ khác trường pronunciation đã được sửa.
  // Mong đợi: Khóa activity được cập nhật để tái sử dụng bản ghi cũ.
  @Test void correctedPronunciationKeepsTheExistingActivity() throws Exception {
    var db = syncAfterEdit(c -> c.replaceFirst("\"pronunciation\"\\s*:\\s*\"[^\"]*\"", "\"pronunciation\":\"/old/\""));
    verify(db, times(1)).update(startsWith("UPDATE course_package_entities SET entity_key="),
        any(), any(), eq(OTHER), eq("old-key"));
  }

  private static final String FOUNDATION = "Nen_tang_Bac_1_A1_Am_va_chu_tieng_Viet";

  /** Syncs the foundation course when its stored "bánh mì" matching activity differs from the workbook. */
  private ContentStore syncMatchingAfterEdit(java.util.function.UnaryOperator<String> storedContent) throws Exception {
    var json = new ObjectMapper();
    var db = mock(ContentStore.class);
    var identities = mock(CoursePackageEntityMap.class);
    var migration = new CoursePackageIdentityMigration(db, identities, json);
    ReflectionTestUtils.setField(migration, "root", ROOT);
    var workbook = Files.readAllBytes(ROOT.resolve(FOUNDATION).resolve(FOUNDATION + ".xlsx"));
    var book = CoursePackageWorkbookRows.read(workbook, json);
    Map<String,CoursePackageEntityMap.Entity> activities = new HashMap<>();
    int edited = 0;
    long id = 0;
    for (var row : book.rows("ACTIVITIES")) {
      id++;
      String current = row.get("contentJson");
      if ("MATCHING".equals(row.get("activityType")) && current.contains("\"banh mi\"")) {
        edited++;
        String stored = storedContent.apply(current);
        assertNotEquals(current, stored);
        activities.put("old-key", new CoursePackageEntityMap.Entity(id, null));
        when(identities.entities(FOUNDATION, "LESSON"))
            .thenReturn(Map.of(row.get("lessonKey"), new CoursePackageEntityMap.Entity(7L, null)));
        when(db.rows(contains("FROM lesson_activities WHERE id=?"), eq(id))).thenReturn(List.of(Map.of(
            "lessonId", 7L, "activityType", row.get("activityType"), "contentJson", stored)));
      } else activities.put(book.activityKey(row), new CoursePackageEntityMap.Entity(id, null));
    }
    assertEquals(1, edited);
    when(identities.entities(FOUNDATION, "ACTIVITY")).thenReturn(activities);
    migration.apply(FOUNDATION, 42L, workbook);
    return db;
  }

  // Trường hợp: Bản cũ ghi đáp án "bread or sandwich", file mới ghi "banh mi".
  // Mong đợi: Dùng lại activity cũ để học viên không mất tiến độ.
  @Test void correctedOptionLabelKeepsTheExistingActivity() throws Exception {
    var db = syncMatchingAfterEdit(c -> c.replace("banh mi", "bread or sandwich"));
    verify(db, times(1)).update(startsWith("UPDATE course_package_entities SET entity_key="),
        any(), any(), eq(FOUNDATION), eq("old-key"));
  }

  // Trường hợp: Cặp đáp án đúng thay đổi, không chỉ chữ hiển thị.
  // Mong đợi: Không ánh xạ lại vì đây là bài tập khác.
  @Test void changedCorrectAnswerIsNotRelinked() throws Exception {
    var db = syncMatchingAfterEdit(c -> c.replace("\"l1\":\"r1\"", "\"l1\":\"r2\""));
    verify(db, never()).update(anyString(), any(), any(), any(), any());
  }

  // Trường hợp: Nội dung cũ khác từ tiếng Việt thay vì chỉ khác pronunciation.
  // Mong đợi: Không ánh xạ lại activity có nội dung không tương ứng.
  @Test void otherContentChangesAreNotRelinked() throws Exception {
    var db = syncAfterEdit(c -> c.replaceFirst("\"wordVi\"\\s*:\\s*\"[^\"]*\"", "\"wordVi\":\"khác\""));
    verify(db, never()).update(anyString(), any(), any(), any(), any());
  }
}
