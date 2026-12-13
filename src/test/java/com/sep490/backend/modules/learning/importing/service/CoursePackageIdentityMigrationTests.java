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

class CoursePackageIdentityMigrationTests {
  private static final Path ROOT = Path.of("course-packages");
  private static final String NAME = "A1_2_Thoi_gian_cuoc_hen_va_gia_dinh";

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
}
