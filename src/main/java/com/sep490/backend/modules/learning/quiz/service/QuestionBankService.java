package com.sep490.backend.modules.learning.quiz.service;
import com.sep490.backend.modules.learning.authoring.dto.ContentRequests;
import com.sep490.backend.modules.learning.shared.util.ContentList;
import com.sep490.backend.modules.learning.shared.util.ContentRules;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import com.sep490.backend.modules.learning.shared.dto.PageResponse;


import static com.sep490.backend.modules.learning.shared.repository.ContentStore.*;

import com.sep490.backend.common.exception.ContentException;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Nghiệp vụ ngân hàng câu hỏi.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QuestionBankService {
  private final ContentStore db;
  private final QuestionScoring scoring;

  /** Danh sách. */
  public PageResponse<Map<String, Object>> list(Map<String, String> p) {
    return listForEditor(p, null);
  }

  public PageResponse<Map<String, Object>> listForEditor(Map<String, String> p, Long author) {
    return ContentList.query(
        db,
        "SELECT q.*",
        "FROM questions q",
        author == null ? "1=1" : "(q.status='PUBLISHED' OR q.created_by=" + author + ")",
        "q.prompt,q.topic",
        Map.of(
            "questionType",
            "q.question_type",
            "difficulty",
            "q.difficulty",
            "topic",
            "q.topic",
            "status",
            "q.status"),
        Map.of("id", "q.id", "updatedAt", "q.updated_at"),
        p);
  }

  /** Chi tiết. */
  public Map<String, Object> detail(long id) {
    var q = db.one("SELECT * FROM questions WHERE id=?", id);
    var versions =
        db.rows(
            "SELECT * FROM question_versions WHERE question_id=? ORDER BY version_number DESC", id);
    for (var v : versions) {
      v.put("options", db.json(v.remove("optionsSnapshotJson")));
      v.put("correctAnswerJson", db.json(v.get("correctAnswerJson")));
    }
    q.put("versions", versions);
    return q;
  }

  @Transactional
  public long create(ContentRequests.Question r) {
    return create(r, null);
  }

  /** Tạo câu hỏi. */
  @Transactional
  public long create(ContentRequests.Question r, Long author) {
    validate(r);
    long id =
        db.insert(
            "INSERT INTO"
                + " questions(question_type,prompt,explanation,difficulty,topic,image_url,audio_url,status)"
                + " VALUES(?,?,?,?,?,?,?,?)",
            r.questionType(),
            r.prompt(),
            r.explanation(),
            r.difficulty(),
            r.topic(),
            r.imageUrl(),
            r.audioUrl(),
            status(r));
    snapshot(id, 1, r);
    if (author != null) db.update("UPDATE questions SET created_by=? WHERE id=?", author, id);
    return id;
  }

  /** Kiểm tra quyền xem/sửa. */
  public void assertCanView(long id, long author) {
    db.one("SELECT id FROM questions WHERE id=? AND (status='PUBLISHED' OR created_by=?)", id, author);
  }

  public void assertCanEdit(long id, long author) {
    if (db.count("SELECT count(*) FROM questions WHERE id=? AND created_by=?", id, author) == 0)
      throw ContentException.forbidden("QUESTION_NOT_OWNED", "You can only edit questions created by you.");
  }

  public boolean isCreatedByContentManager(long id) {
    return db.count("SELECT count(*) FROM questions q JOIN users u ON u.id=q.created_by"
        + " WHERE q.id=? AND u.role='CONTENT_CREATOR'", id) > 0;
  }

  /** Không cho sửa câu hỏi thuộc khóa học đã duyệt. */
  public void assertNotInReviewedCourse(long id) {
    if (db.count("SELECT count(*) FROM quiz_questions qq JOIN quizzes q ON q.id=qq.quiz_id"
        + " JOIN courses c ON c.id=q.course_id JOIN users u ON u.id=c.created_by"
        + " WHERE qq.question_id=? AND u.role='CONTENT_CREATOR'"
        + " AND c.status NOT IN ('DRAFT','REJECTED')", id) > 0)
      throw ContentException.conflict("QUESTION_IN_REVIEWED_COURSE",
          "Questions in submitted or published courses cannot be changed.");
  }

  /** Sửa câu hỏi. */
  @Transactional
  public void edit(long id, ContentRequests.Question r) {
    var q = db.one("SELECT * FROM questions WHERE id=? FOR UPDATE", id);
    validate(r);
    long v = id(q, "currentVersion") + 1;
    db.update(
        "UPDATE questions SET"
            + " question_type=?,prompt=?,explanation=?,difficulty=?,topic=?,image_url=?,audio_url=?,status=?,current_version=?,updated_at=CURRENT_TIMESTAMP"
            + " WHERE id=?",
        r.questionType(),
        r.prompt(),
        r.explanation(),
        r.difficulty(),
        r.topic(),
        r.imageUrl(),
        r.audioUrl(),
        status(r),
        v,
        id);
    snapshot(id, v, r);
  }

  private String status(ContentRequests.Question r) {
    return r.status() == null ? "DRAFT" : r.status();
  }

  private void validate(ContentRequests.Question r) {
    ContentRules.member(r.difficulty(), Set.of("EASY", "MEDIUM", "HARD"));
    ContentRules.member(status(r), ContentRules.STATUSES);
    ContentRules.url(r.imageUrl());
    ContentRules.url(r.audioUrl());
    scoring.validate(r.questionType(), r.options(), r.correctAnswerJson());
  }

  private void snapshot(long id, long v, ContentRequests.Question r) {
    db.update("UPDATE questions SET prompt_vi=COALESCE(?,prompt_vi),explanation_vi=COALESCE(?,explanation_vi) WHERE id=?",r.promptVi(),r.explanationVi(),id);
    var bilingual = db.one("SELECT prompt_vi,explanation_vi FROM questions WHERE id=?",id);
    db.insert(
        "INSERT INTO"
            + " question_versions(question_id,version_number,question_type,prompt,explanation,difficulty,image_url,audio_url,correct_answer_json,options_snapshot_json,prompt_vi,explanation_vi)"
            + " VALUES(?,?,?,?,?,?,?,?,?,?,?,?)",
        id,
        v,
        r.questionType(),
        r.prompt(),
        r.explanation(),
        r.difficulty(),
        r.imageUrl(),
        r.audioUrl(),
        db.encode(r.correctAnswerJson()),
        db.encode(scoring.safeOptions(r.options())),bilingual.get("promptVi"),bilingual.get("explanationVi"));
  }
}
