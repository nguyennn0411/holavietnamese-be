/**
 * Sửa các media còn thiếu/lỗi của khóa học đã nhập.
 */
package com.sep490.backend.modules.learning.importing.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.sep490.backend.modules.learning.authoring.dto.ContentRequests;
import com.sep490.backend.modules.learning.quiz.service.QuestionBankService;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Repairs media fields on an already imported package without recreating learning entities. */
@Service
@RequiredArgsConstructor
public class CoursePackageMediaRepair {
  private final ContentStore db;
  private final CoursePackageEntityMap identities;
  private final QuestionBankService questions;
  private final ObjectMapper json;

  /** Sửa media. */
  public int repair(String packageName,long courseId,byte[] preparedWorkbook) throws Exception {
    var book=CoursePackageWorkbookRows.read(preparedWorkbook,json);
    if(!book.course().get("code").equals(db.one("SELECT code FROM courses WHERE id=? FOR UPDATE",courseId).get("code")))
      throw new IllegalStateException("Course package identity changed");
    int updated=0;
    String cover=book.course().get("coverUrl");
    if(cover!=null&&!cover.isBlank())
      updated+=db.update("UPDATE courses SET thumbnail_url=? WHERE id=? AND (thumbnail_url IS NULL OR thumbnail_url<>?)",
          cover,courseId,cover);
    boolean isRequired="true".equalsIgnoreCase(book.course().get("isRequired"));
    updated+=db.update("UPDATE courses SET is_required=? WHERE id=? AND (is_required IS NULL OR is_required<>?)",
        isRequired,courseId,isRequired);
    var activityIds=identities.entities(packageName,"ACTIVITY");
    for(var row:book.rows("ACTIVITIES")) {
      var mapped=activityIds.get(book.activityKey(row));
      if(mapped==null)throw new IllegalStateException("Unmapped package activity; media repair requires identity review");
      var old=db.one("SELECT content_json,status FROM lesson_activities WHERE id=? FOR UPDATE",mapped.id());
      ObjectNode current=(ObjectNode)json.readTree(old.get("contentJson").toString());
      JsonNode desired=json.readTree(row.get("contentJson"));
      boolean wasPending=current.path("pendingMedia").asBoolean(false);
      boolean changed=copyResolvedImages(current,desired);
      if(!desired.path("pendingMedia").asBoolean(false) && wasPending) {
        current.remove("pendingMedia");changed=true;
      }
      if(changed) {
        String status=wasPending&&!current.path("pendingMedia").asBoolean(false)?"PUBLISHED":old.get("status").toString();
        db.update("UPDATE lesson_activities SET content_json=?,status=?,updated_at=CURRENT_TIMESTAMP WHERE id=?",
            db.encode(current),status,mapped.id());
        updated++;
      }
    }
    var questionIds=identities.entities(packageName,"QUESTION");
    Set<String> visited=new HashSet<>();
    for(var row:book.rows("QUESTIONS")) {
      String key=row.get("questionKey");if(!visited.add(key))continue;
      var mapped=questionIds.get(key);
      if(mapped==null)throw new IllegalStateException("Unmapped package question; media repair requires identity review: "+key);
      var old=db.one("SELECT q.*,v.correct_answer_json,v.options_snapshot_json FROM questions q"
          +" JOIN question_versions v ON v.question_id=q.id AND v.version_number=q.current_version"
          +" WHERE q.id=? FOR UPDATE",mapped.id());
      String image=(String)old.get("imageUrl");
      String incoming=row.get("imageUrl");
      if(incoming!=null&&!incoming.isBlank())image=incoming;
      JsonNode options=db.json(old.get("optionsSnapshotJson"));
      boolean changed=copyResolvedImages(options,json.readTree(row.get("optionsJson")));
      changed|=!Objects.equals(image,old.get("imageUrl"));
      if(changed) {
        questions.edit(mapped.id(),new ContentRequests.Question(old.get("questionType").toString(),
            old.get("prompt").toString(),nullable(old.get("explanation")),old.get("difficulty").toString(),
            nullable(old.get("topic")),image,nullable(old.get("audioUrl")),old.get("status").toString(),
            db.json(old.get("correctAnswerJson")),options,nullable(old.get("promptVi")),nullable(old.get("explanationVi"))));
        updated++;
      }
    }
    return updated;
  }

  private boolean copyResolvedImages(JsonNode current,JsonNode desired) {
    boolean changed=false;
    if(current instanceof ObjectNode target && desired.isObject()) {
      JsonNode incoming=desired.path("imageUrl");
      if(incoming.isTextual()&&!incoming.asText().isBlank()&&!incoming.equals(target.path("imageUrl"))) {
        target.set("imageUrl",incoming);changed=true;
      }
      for(var fields=desired.fields();fields.hasNext();) {
        var field=fields.next();
        if(field.getKey().equals("imageUrl"))continue;
        JsonNode previous=target.get(field.getKey());
        if(previous!=null)changed|=copyResolvedImages(previous,field.getValue());
      }
    } else if(current instanceof ArrayNode target && desired.isArray()) {
      if(target.size()!=desired.size())throw new IllegalStateException("Nested media array changed; manual review required");
      for(int i=0;i<target.size();i++)changed|=copyResolvedImages(target.get(i),desired.get(i));
    }
    return changed;
  }
  private static String nullable(Object value) {return value==null?null:value.toString();}
}
