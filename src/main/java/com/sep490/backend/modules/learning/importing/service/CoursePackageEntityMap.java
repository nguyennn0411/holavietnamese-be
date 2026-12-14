/**
 * Lưu ánh xạ khóa trong gói khóa học ↔ id trong CSDL (để cập nhật đúng bản ghi).
 */
package com.sep490.backend.modules.learning.importing.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Persistent package keys keep learning entities stable across package revisions. */
@Component
@RequiredArgsConstructor
public class CoursePackageEntityMap {
  private final ContentStore db;
  private final ObjectMapper json;

  /** Ghi ánh xạ cho khóa học mới nhập. */
  public void captureNew(String packageName,long courseId,byte[] bytes) throws Exception {
    var book=CoursePackageWorkbookRows.read(bytes,json);
    put(packageName,"COURSE",book.course().get("code"),courseId,null);
    var modules=db.rows("SELECT id FROM course_units WHERE course_id=? ORDER BY sort_order,id",courseId);
    exact("MODULES",book.rows("MODULES").size(),modules.size());
    for(int i=0;i<modules.size();i++)put(packageName,"MODULE",book.rows("MODULES").get(i).get("moduleKey"),id(modules.get(i)),null);
    Map<String,Long> lessons=new HashMap<>();
    for(var row:book.rows("LESSONS")) {
      var found=db.rows("SELECT id FROM lessons WHERE course_id=? AND code=?",courseId,row.get("code"));
      exact("LESSON "+row.get("code"),1,found.size());
      long id=id(found.getFirst());lessons.put(row.get("lessonKey"),id);
      put(packageName,"LESSON",row.get("lessonKey"),id,null);
    }
    var quizzes=db.rows("SELECT id FROM quizzes WHERE course_id=? ORDER BY id",courseId);
    exact("QUIZZES",book.rows("QUIZZES").size(),quizzes.size());
    for(int i=0;i<quizzes.size();i++)put(packageName,"QUIZ",book.rows("QUIZZES").get(i).get("quizKey"),id(quizzes.get(i)),null);
    var questions=db.rows("SELECT DISTINCT q.id FROM questions q JOIN quiz_questions qq ON qq.question_id=q.id"
        +" JOIN quizzes z ON z.id=qq.quiz_id WHERE z.course_id=? ORDER BY q.id",courseId);
    Set<String> keys=new LinkedHashSet<>();for(var row:book.rows("QUESTIONS"))keys.add(row.get("questionKey"));
    exact("QUESTIONS",keys.size(),questions.size());int index=0;
    for(String key:keys)put(packageName,"QUESTION",key,id(questions.get(index++)),null);
    Map<String,Integer> positions=new HashMap<>();Set<String> fingerprints=new HashSet<>();
    for(var row:book.rows("ACTIVITIES")) {
      String lessonKey=row.get("lessonKey");int order=positions.merge(lessonKey,1,Integer::sum);
      String key=book.activityKey(row);
      if(!fingerprints.add(key))throw new IllegalStateException("Ambiguous activity identity: "+lessonKey);
      var found=db.rows("SELECT id FROM lesson_activities WHERE lesson_id=? AND order_index=?",lessons.get(lessonKey),order);
      exact("ACTIVITY "+lessonKey+"/"+order,1,found.size());
      put(packageName,"ACTIVITY",key,id(found.getFirst()),book.activityFingerprint(row));
    }
  }

  /** Recover mappings from a pre-mapping import; skips brand-new entities while rejecting ambiguous matches. */
  public void bootstrapExisting(String packageName,long courseId,byte[] bytes) throws Exception {
    if(!entities(packageName,"COURSE").isEmpty())return;
    var book=CoursePackageWorkbookRows.read(bytes,json);
    Map<String,Long> modules=new HashMap<>();
    for(var source:book.rows("MODULES")) {
      var found=db.rows("SELECT id FROM course_units WHERE course_id=? AND title_en=? AND status<>'ARCHIVED'",courseId,source.get("titleEn"));
      if(found.size()>1)throw new IllegalStateException("Ambiguous legacy MODULE "+source.get("moduleKey"));
      if(found.size()==1)modules.put(source.get("moduleKey"),id(found.getFirst()));
    }
    Map<String,Long> lessons=new HashMap<>();
    Map<String,Set<Long>> unitsByModule=new HashMap<>();
    for(var source:book.rows("LESSONS")) {
      var found=db.rows("SELECT id,unit_id FROM lessons WHERE course_id=? AND code=?",courseId,source.get("code"));
      if(found.size()>1)throw new IllegalStateException("Ambiguous legacy LESSON "+source.get("lessonKey"));
      if(found.size()==1) {
        lessons.put(source.get("lessonKey"),id(found.getFirst()));
        Object unit=found.getFirst().get("unitId");
        if(unit!=null)unitsByModule.computeIfAbsent(source.get("moduleKey"),k->new HashSet<>()).add(((Number)unit).longValue());
      }
    }
    // Lesson codes are a stronger identity than module titles, which editors may rename in Course Studio.
    // When every existing lesson of a package module sits in one unit, that unit is the module.
    unitsByModule.forEach((moduleKey,units)->{
      if(units.size()==1)modules.put(moduleKey,units.iterator().next());
    });
    if(new HashSet<>(modules.values()).size()!=modules.size())
      throw new IllegalStateException("Ambiguous legacy MODULE mapping: two package modules resolve to one unit");
    Map<String,Long> quizzes=new HashMap<>();
    for(var source:book.rows("QUIZZES")) {
      Long lesson=source.get("lessonKey").isBlank()?null:lessons.get(source.get("lessonKey"));
      if(!"COURSE".equals(source.get("quizType"))&&lesson==null)continue;
      var found=db.rows("SELECT id FROM quizzes WHERE course_id=? AND quiz_type=? AND title=?"
          +" AND (lesson_id <=> ? OR (quiz_type='COURSE' AND lesson_id IS NULL)) AND status<>'ARCHIVED'",
          courseId,source.get("quizType"),source.get("titleEn"),lesson);
      if(found.size()>1)throw new IllegalStateException("Ambiguous legacy QUIZ "+source.get("quizKey"));
      if(found.size()==1)quizzes.put(source.get("quizKey"),id(found.getFirst()));
    }
    Map<String,Long> questions=new HashMap<>();
    for(var source:book.rows("QUESTIONS")) {
      String key=source.get("questionKey");if(questions.containsKey(key))continue;
      Long quizId=quizzes.get(source.get("quizKey"));
      if(quizId==null)continue;
      var found=db.rows("SELECT q.id FROM questions q JOIN quiz_questions qq ON qq.question_id=q.id"
          +" WHERE qq.quiz_id=? AND q.prompt=? AND q.question_type=?",
          quizId,source.get("promptEn"),source.get("questionType"));
      if(found.size()>1)throw new IllegalStateException("Ambiguous legacy QUESTION "+key);
      if(found.size()==1)questions.put(key,id(found.getFirst()));
    }
    Map<Long,String> lessonKeys=new HashMap<>();lessons.forEach((k,v)->lessonKeys.put(v,k));
    Map<Long,String> quizKeys=new HashMap<>();quizzes.forEach((k,v)->quizKeys.put(v,k));
    Map<String,Long> activities=new HashMap<>();
    for(var row:db.rows("SELECT a.id,a.lesson_id,a.quiz_id,a.activity_type,a.content_json"
        +" FROM lesson_activities a JOIN lessons l ON l.id=a.lesson_id WHERE l.course_id=? AND a.status<>'ARCHIVED'",courseId)) {
      long id=id(row);String lessonKey=lessonKeys.get(((Number)row.get("lessonId")).longValue());
      if(lessonKey==null)continue;
      String quizKey=row.get("quizId")==null?"":quizKeys.get(((Number)row.get("quizId")).longValue());
      if(quizKey==null)continue;
      Map<String,String> fields=Map.of("lessonKey",lessonKey,"activityType",row.get("activityType").toString(),
          "quizKey",quizKey,"contentJson",row.get("contentJson").toString());
      String key=book.activityKey(fields);
      if(activities.putIfAbsent(key,id)!=null)throw new IllegalStateException("Ambiguous legacy activity content: "+lessonKey);
    }
    put(packageName,"COURSE",book.course().get("code"),courseId,null);
    modules.forEach((k,v)->put(packageName,"MODULE",k,v,null));
    lessons.forEach((k,v)->put(packageName,"LESSON",k,v,null));
    quizzes.forEach((k,v)->put(packageName,"QUIZ",k,v,null));
    questions.forEach((k,v)->put(packageName,"QUESTION",k,v,null));
    activities.forEach((k,v)->put(packageName,"ACTIVITY",k,v,null));
  }

  /** Lấy ánh xạ theo loại. */
  public Map<String,Entity> entities(String packageName,String type) {
    Map<String,Entity> result=new HashMap<>();
    for(var row:db.rows("SELECT entity_key,entity_id,fingerprint FROM course_package_entities WHERE package_name=? AND entity_type=?",packageName,type))
      result.put((String)row.get("entityKey"),new Entity(id(row),(String)row.get("fingerprint")));
    return result;
  }
  /** Thêm ánh xạ. */
  public void put(String packageName,String type,String key,long id,String fingerprint) {
    db.update("INSERT INTO course_package_entities(package_name,entity_type,entity_key,entity_id,fingerprint) VALUES(?,?,?,?,?)"
        +" ON DUPLICATE KEY UPDATE fingerprint=VALUES(fingerprint)",packageName,type,key,id,fingerprint);
  }
  public record Entity(long id,String fingerprint) {}
  private static long id(Map<String,Object> row) {return ((Number)row.getOrDefault("entityId",row.get("id"))).longValue();}
  private static void exact(String kind,int expected,int actual) {
    if(expected!=actual)throw new IllegalStateException(kind+" identity mapping mismatch: expected "+expected+", found "+actual);
  }
}
