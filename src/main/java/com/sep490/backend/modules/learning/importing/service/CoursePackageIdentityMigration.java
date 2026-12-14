/**
 * Chuyển đổi định danh cũ của gói khóa học sang ánh xạ mới.
 */
package com.sep490.backend.modules.learning.importing.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** Applies optional, verified identity hints before a revised package is synchronized. */
@Service
@RequiredArgsConstructor
public class CoursePackageIdentityMigration {
  private final ContentStore db;
  private final CoursePackageEntityMap identities;
  private final ObjectMapper json;
  @Value("${app.course-packages.path:course-packages}") private Path root;

  /** Thực hiện chuyển đổi. */
  public void apply(String packageName, long courseId, byte[] workbook) throws Exception {
    relinkCorrectedPronunciations(packageName, CoursePackageWorkbookRows.read(workbook, json));
    Path media = root.resolve(packageName).resolve("media");
    Path activities = media.resolve("activity_identity_migration.csv");
    Path questions = media.resolve("question_identity_migration.csv");
    if (!Files.exists(activities) && !Files.exists(questions)) return;
    if (!Files.isRegularFile(activities) || !Files.isRegularFile(questions))
      throw new IllegalStateException("Both identity migration manifests are required");
    var book = CoursePackageWorkbookRows.read(workbook, json);
    validateQuestions(questions, book);
    migrateActivities(activities, packageName, courseId, book);
  }

  /**
   * Activity keys hash the whole content, so correcting a transcription would otherwise archive the
   * activity and drop its learner progress. Pairs are relinked only when the match is unique.
   */
  private void relinkCorrectedPronunciations(String packageName, CoursePackageWorkbookRows book) {
    var existing = identities.entities(packageName, "ACTIVITY");
    Map<String,List<Map<String,String>>> incoming = new HashMap<>();
    Set<String> wantedKeys = new HashSet<>();
    for (var row : book.rows("ACTIVITIES")) {
      String key = book.activityKey(row);
      wantedKeys.add(key);
      if (!existing.containsKey(key))
        incoming.computeIfAbsent(book.activityKeyIgnoringPronunciation(row), ignored -> new ArrayList<>()).add(row);
    }
    if (incoming.isEmpty()) return;
    Map<Long,String> lessons = keysById(packageName, "LESSON"), quizzes = keysById(packageName, "QUIZ");
    Map<String,List<String>> previous = new HashMap<>();
    for (var entry : existing.entrySet()) {
      if (wantedKeys.contains(entry.getKey())) continue;
      var found = db.rows("SELECT lesson_id,quiz_id,activity_type,content_json FROM lesson_activities WHERE id=?"
          + " AND status<>'ARCHIVED'", entry.getValue().id());
      if (found.size() != 1) continue;
      var row = found.getFirst();
      String lesson = lessons.get(((Number) row.get("lessonId")).longValue());
      String quiz = row.get("quizId") == null ? "" : quizzes.get(((Number) row.get("quizId")).longValue());
      if (lesson == null || quiz == null) continue;
      previous.computeIfAbsent(book.activityKeyIgnoringPronunciation(Map.of("lessonKey", lesson, "quizKey", quiz,
          "activityType", row.get("activityType").toString(), "contentJson", row.get("contentJson").toString())),
          ignored -> new ArrayList<>()).add(entry.getKey());
    }
    incoming.forEach((key, rows) -> {
      var old = previous.getOrDefault(key, List.of());
      if (rows.size() != 1 || old.size() != 1) return;
      db.update("UPDATE course_package_entities SET entity_key=?,fingerprint=?"
          + " WHERE package_name=? AND entity_type='ACTIVITY' AND entity_key=?",
          book.activityKey(rows.getFirst()), book.activityFingerprint(rows.getFirst()), packageName, old.getFirst());
    });
  }

  private Map<Long,String> keysById(String packageName, String type) {
    Map<Long,String> result = new HashMap<>();
    identities.entities(packageName, type).forEach((key, entity) -> result.put(entity.id(), key));
    return result;
  }

  private void validateQuestions(Path path, CoursePackageWorkbookRows book) throws Exception {
    Set<String> desired = new HashSet<>();
    for (var row : book.rows("QUESTIONS")) desired.add(row.get("questionKey"));
    Set<String> declared = new HashSet<>();
    for (var row : csv(path)) {
      String old = row.get("previousQuestionKey"), next = row.get("newQuestionKey"), action = row.get("action");
      if ("UNCHANGED_EXACT".equals(action)) {
        if (old.isBlank() || !old.equals(next)) throw new IllegalStateException("Invalid unchanged question identity: " + next);
      } else if ("NEW_OR_REVISED_REQUIRES_SAFE_VERSIONING".equals(action)) {
        if (!old.isBlank() || next.isBlank()) throw new IllegalStateException("Revised question needs a new key: " + next);
      } else if ("RETIRED_OR_REVISED_PRESERVE_HISTORY".equals(action)) {
        if (old.isBlank() || !next.isBlank()) throw new IllegalStateException("Invalid retired question identity: " + old);
      } else throw new IllegalStateException("Unknown question identity action: " + action);
      if (!next.isBlank()) {
        if (!desired.contains(next) || !declared.add(next)) throw new IllegalStateException("Question identity not unique in workbook: " + next);
        if (book.rows("QUESTIONS").stream().noneMatch(q -> next.equals(q.get("questionKey")) && row.get("quizKey").equals(q.get("quizKey"))))
          throw new IllegalStateException("Question quiz identity mismatch: " + next);
      }
    }
    if (!declared.equals(desired)) throw new IllegalStateException("Question identity manifest does not cover workbook questions");
  }

  private void migrateActivities(Path path, String packageName, long courseId, CoursePackageWorkbookRows book) throws Exception {
    Map<String,List<Map<String,String>>> byLesson = new HashMap<>();
    for (var row : book.rows("ACTIVITIES")) byLesson.computeIfAbsent(row.get("lessonKey"), ignored -> new ArrayList<>()).add(row);
    Map<String,String> lessonCodes = new HashMap<>();
    for (var row : book.rows("LESSONS")) lessonCodes.put(row.get("lessonKey"), row.get("code"));
    Map<String,CoursePackageEntityMap.Entity> existing = identities.entities(packageName, "ACTIVITY");
    Set<String> declared = new HashSet<>();
    Set<Long> reused = new HashSet<>();
    for (var row : csv(path)) {
      String lessonKey = row.get("lessonKey"), next = row.get("newActivityOrder"), previous = row.get("previousActivityOrder");
      if (next.isBlank()) continue; // Retired activities stay archived with their progress.
      int newPosition = position(next);
      var lessonRows = byLesson.get(lessonKey);
      if (lessonRows == null || newPosition > lessonRows.size()) throw new IllegalStateException("Unknown new activity position: " + lessonKey + "/" + next);
      var wanted = lessonRows.get(newPosition - 1);
      if (!Objects.equals(wanted.get("activityType"), row.get("activityType"))
          || !Objects.equals(wanted.get("titleVi"), row.get("titleVi")))
        throw new IllegalStateException("Activity identity does not match workbook: " + lessonKey + "/" + next);
      String slot = lessonKey + "/" + next;
      if (!declared.add(slot)) throw new IllegalStateException("Duplicate activity migration slot: " + slot);
      if (previous.isBlank()) continue;
      String code = lessonCodes.get(lessonKey);
      String newKey = book.activityKey(wanted);
      var alreadyMapped = existing.get(newKey);
      if (alreadyMapped != null) {
        var current = db.rows("SELECT a.id,a.activity_type,a.title_vi FROM lesson_activities a JOIN lessons l ON l.id=a.lesson_id"
            + " WHERE a.id=? AND l.course_id=? AND l.code=?", alreadyMapped.id(), courseId, code);
        if (current.size() != 1 || !row.get("activityType").equals(current.getFirst().get("activityType"))
            || !row.get("titleVi").equals(current.getFirst().get("titleVi")) || !reused.add(alreadyMapped.id()))
          throw new IllegalStateException("Mapped activity identity cannot be verified: " + slot);
        continue;
      }
      var found = db.rows("SELECT a.id,a.activity_type,a.title_vi FROM lesson_activities a JOIN lessons l ON l.id=a.lesson_id"
          + " WHERE l.course_id=? AND l.code=? AND a.order_index=?", courseId, code, position(previous));
      if (found.size() != 1 || !row.get("activityType").equals(found.getFirst().get("activityType"))
          || !row.get("titleVi").equals(found.getFirst().get("titleVi")))
        throw new IllegalStateException("Existing activity identity cannot be verified: " + lessonKey + "/" + previous);
      long id = ((Number) found.getFirst().get("id")).longValue();
      if (!reused.add(id)) throw new IllegalStateException("Activity identity reused twice: " + id);
      String oldKey = existing.entrySet().stream().filter(e -> e.getValue().id() == id).map(Map.Entry::getKey).findFirst()
          .orElseThrow(() -> new IllegalStateException("Existing activity lacks package identity: " + id));
      var mapped = existing.get(newKey);
      if (mapped != null && mapped.id() != id) throw new IllegalStateException("New activity identity belongs to another row: " + slot);
      if (!oldKey.equals(newKey)) {
        int changed = db.update("UPDATE course_package_entities SET entity_key=?,fingerprint=?"
            + " WHERE package_name=? AND entity_type='ACTIVITY' AND entity_key=? AND entity_id=?",
            newKey, book.activityFingerprint(wanted), packageName, oldKey, id);
        if (changed != 1) throw new IllegalStateException("Activity identity changed concurrently: " + slot);
      }
    }
    if (declared.size() != book.rows("ACTIVITIES").size())
      throw new IllegalStateException("Activity identity manifest does not cover workbook activities");
  }

  private static int position(String value) {
    if (!value.matches("A[0-9]{2,}")) throw new IllegalStateException("Invalid activity position: " + value);
    return Integer.parseInt(value.substring(1));
  }

  private static List<Map<String,String>> csv(Path path) throws Exception {
    String content = Files.readString(path);
    if (content.startsWith("\uFEFF")) content = content.substring(1);
    try (var reader = new StringReader(content);
        var parser = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).get().parse(reader)) {
      List<Map<String,String>> rows = new ArrayList<>();
      for (var record : parser) rows.add(record.toMap());
      return rows;
    }
  }
}
