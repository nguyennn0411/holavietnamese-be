package com.sep490.backend.modules.learning.importing.service;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;

/**
 * Kiểm thử khôi phục ánh xạ thực thể khi nhận khóa học đã có từ trước.
 * Loại kiểm thử: Unit Test; bao gồm module đổi tên và bài học nằm ở nhiều module.
 */
class CoursePackageEntityMapBootstrapTests {
  private static final Path ROOT = Path.of("course-packages");
  private static final String NAME = "A1_1_Gap_go_va_gioi_thieu_ban_than";
  private static final String INSERT = "INSERT INTO course_package_entities";

  // Trường hợp: Tên module đã đổi nhưng các bài học cùng thuộc unit 7.
  // Mong đợi: Khôi phục ánh xạ module M01 tới ID 7.
  @Test void renamedModuleIsRecoveredFromItsLessonsUnit() throws Exception {
    var db = mock(ContentStore.class);
    var lessonIds = new AtomicLong(100);
    // No module matches by title (renamed in Course Studio); every lesson sits in unit 7.
    when(db.rows(contains("FROM lessons WHERE course_id=? AND code=?"), eq(42L), anyString()))
        .thenAnswer(inv -> List.of(Map.of("id", lessonIds.incrementAndGet(), "unitId", 7L)));

    new CoursePackageEntityMap(db, new ObjectMapper()).bootstrapExisting(NAME, 42L, workbook());

    verify(db).update(startsWith(INSERT), eq(NAME), eq("MODULE"), eq("M01"), eq(7L), isNull());
  }

  // Trường hợp: Bài học của cùng module gói nằm ở các unit khác nhau.
  // Mong đợi: Không tự đoán và không ghi ánh xạ module.
  @Test void lessonsSpreadAcrossUnitsAreNotGuessed() throws Exception {
    var db = mock(ContentStore.class);
    var lessonIds = new AtomicLong(100);
    when(db.rows(contains("FROM lessons WHERE course_id=? AND code=?"), eq(42L), anyString()))
        .thenAnswer(inv -> {
          long id = lessonIds.incrementAndGet();
          return List.of(Map.of("id", id, "unitId", id));
        });

    new CoursePackageEntityMap(db, new ObjectMapper()).bootstrapExisting(NAME, 42L, workbook());

    verify(db, never()).update(startsWith(INSERT), eq(NAME), eq("MODULE"), any(), anyLong(), any());
  }

  private static byte[] workbook() throws Exception {
    return Files.readAllBytes(ROOT.resolve(NAME).resolve(NAME + ".xlsx"));
  }
}
