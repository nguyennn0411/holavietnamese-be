/**
 * Cập nhật bản nháp khóa học từ gói khóa học (đồng bộ thay đổi).
 */
package com.sep490.backend.modules.learning.importing.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.modules.learning.authoring.dto.ContentRequests;
import com.sep490.backend.modules.learning.authoring.service.ActivityService;
import com.sep490.backend.modules.learning.authoring.service.CourseContentService;
import com.sep490.backend.modules.learning.quiz.service.QuestionBankService;
import com.sep490.backend.modules.learning.quiz.service.QuizService;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.math.BigDecimal;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Applies unambiguous package changes to a draft without replacing learner-owned rows. */
@Service
@RequiredArgsConstructor
public class CoursePackageDraftUpdater {
  private final ContentStore db;
  private final CoursePackageEntityMap identities;
  private final CourseContentService courses;
  private final ActivityService activities;
  private final QuizService quizzes;
  private final QuestionBankService questions;
  private final ObjectMapper json;

  /** Cập nhật. */
  public void update(String packageName,long courseId,byte[] bytes,long author) throws Exception {
    var book=CoursePackageWorkbookRows.read(bytes,json);
    var current=db.one("SELECT * FROM courses WHERE id=? FOR UPDATE",courseId);
    if("ARCHIVED".equals(current.get("status")))
      throw new IllegalStateException("Archived course requires manual review before package update");
    if(!book.course().get("code").equals(current.get("code")))
      throw new IllegalStateException("Package course code changed");
    if(identities.entities(packageName,"COURSE").isEmpty())
      throw new IllegalStateException("Existing import has no stable entity mapping; manual identity review required");
    var c=book.course();
    courses.edit(courseId,new ContentRequests.Course(c.get("code"),c.get("slug"),c.get("titleEn"),c.get("descriptionEn"),
        c.get("level"),blank(c.get("coverUrl")),integer(c,"estimatedMinutes"),c.get("learningOutcomes"),yes(c,"isFree"),
        blank(c.get("titleVi")),blank(c.get("descriptionVi")),yes(c,"isRequired")));
    Map<String,Long> moduleIds=upsertModules(packageName,courseId,book);
    Map<String,Long> lessonIds=upsertLessons(packageName,book,moduleIds);
    Map<String,Long> quizIds=upsertQuizzes(packageName,courseId,book,lessonIds);
    Map<String,Long> questionIds=upsertQuestions(packageName,book,quizIds,author);
    upsertActivities(packageName,book,lessonIds,quizIds);
    archiveRemoved(packageName,"MODULE",book.rows("MODULES").stream().map(r->r.get("moduleKey")).toList(),"course_units","status");
    archiveRemovedLessons(packageName,book.rows("LESSONS").stream().map(r->r.get("lessonKey")).toList());
    archiveRemoved(packageName,"QUIZ",book.rows("QUIZZES").stream().map(r->r.get("quizKey")).toList(),"quizzes","status");
    archiveRemoved(packageName,"QUESTION",questionIds.keySet(),"questions","status");
  }

  private Map<String,Long> upsertModules(String name,long course,CoursePackageWorkbookRows book) {
    var existing=identities.entities(name,"MODULE");Map<String,Long> ids=new HashMap<>();
    for(var row:book.rows("MODULES")) {
      String key=row.get("moduleKey");
      var value=new ContentRequests.Module(row.get("titleEn"),row.get("descriptionEn"),blank(row.get("titleVi")),blank(row.get("descriptionVi")));
      long id=existing.containsKey(key)?existing.get(key).id():courses.addModule(course,value);
      if(existing.containsKey(key))courses.editModule(id,value);
      identities.put(name,"MODULE",key,id,null);ids.put(key,id);
    }
    return ids;
  }

  private Map<String,Long> upsertLessons(String name,CoursePackageWorkbookRows book,Map<String,Long> modules) {
    var existing=identities.entities(name,"LESSON");Map<String,Long> ids=new HashMap<>();
    for(var row:book.rows("LESSONS")) {
      String key=row.get("lessonKey");
      List<Long> prerequisites=List.of();
      var value=lesson(row,prerequisites);
      long id=existing.containsKey(key)?existing.get(key).id():courses.addLesson(modules.get(row.get("moduleKey")),value);
      if(existing.containsKey(key)) {
        long currentModule=((Number)db.one("SELECT unit_id FROM lessons WHERE id=?",id).get("unitId")).longValue();
        if(currentModule!=modules.get(row.get("moduleKey")))throw new IllegalStateException("Moving an existing lesson requires review: "+key);
      }
      identities.put(name,"LESSON",key,id,null);ids.put(key,id);
    }
    for(var row:book.rows("LESSONS")) {
      List<Long> prerequisites=row.get("prerequisiteKeys").isBlank()?List.of():Arrays.stream(row.get("prerequisiteKeys").split(";"))
          .map(String::strip).map(ids::get).toList();
      courses.editLesson(ids.get(row.get("lessonKey")),lesson(row,prerequisites));
    }
    return ids;
  }

  private ContentRequests.Lesson lesson(Map<String,String> r,List<Long> prerequisites) {
    return new ContentRequests.Lesson(r.get("code"),r.get("slug"),r.get("titleEn"),r.get("descriptionEn"),
        r.get("lessonType"),integer(r,"estimatedMinutes"),prerequisites,r.get("learningObjectiveEn"),
        blank(r.get("titleVi")),blank(r.get("descriptionVi")),blank(r.get("learningObjectiveVi")));
  }

  private Map<String,Long> upsertQuizzes(String name,long course,CoursePackageWorkbookRows book,Map<String,Long> lessons) {
    var existing=identities.entities(name,"QUIZ");Map<String,Long> ids=new HashMap<>();
    for(var row:book.rows("QUIZZES")) {
      String key=row.get("quizKey");Long lesson=row.get("lessonKey").isBlank()?null:lessons.get(row.get("lessonKey"));
      var value=new ContentRequests.Quiz(row.get("titleEn"),row.get("descriptionEn"),row.get("quizType"),course,lesson,
          new BigDecimal(row.get("passingScore")),optionalInt(row,"timeLimitMinutes"),null,
          yes(row,"randomizeQuestions"),blank(row.get("titleVi")),blank(row.get("descriptionVi")));
      long id=existing.containsKey(key)?existing.get(key).id():quizzes.create(value);
      if(existing.containsKey(key)) {
        var current=db.one("SELECT lesson_id FROM quizzes WHERE id=?",id);
        // Historical attempts prohibit moving a quiz. Legacy COURSE quizzes can keep a null lesson;
        // their published QUIZ activity supplies the lesson association for readiness.
        if(current.get("lessonId") == null && lesson != null
            && db.count("SELECT count(*) FROM quiz_attempts WHERE quiz_id=?",id)>0) {
          value=new ContentRequests.Quiz(row.get("titleEn"),row.get("descriptionEn"),row.get("quizType"),course,null,
              new BigDecimal(row.get("passingScore")),optionalInt(row,"timeLimitMinutes"),null,
              yes(row,"randomizeQuestions"),blank(row.get("titleVi")),blank(row.get("descriptionVi")));
        }
        quizzes.edit(id,value);
      }
      identities.put(name,"QUIZ",key,id,null);ids.put(key,id);
      if(yes(row,"isFinal"))courses.setFinalAssessment(course,id);
    }
    return ids;
  }

  private Map<String,Long> upsertQuestions(String name,CoursePackageWorkbookRows book,Map<String,Long> quizzesByKey,long author) throws Exception {
    var existing=identities.entities(name,"QUESTION");Map<String,Long> ids=new HashMap<>();
    Map<String,Map<String,String>> definitions=new LinkedHashMap<>();
    for(var row:book.rows("QUESTIONS"))definitions.putIfAbsent(row.get("questionKey"),row);
    for(var entry:definitions.entrySet()) {
      String key=entry.getKey();var row=entry.getValue();
      var value=new ContentRequests.Question(row.get("questionType"),row.get("promptEn"),row.get("explanationEn"),
          row.get("difficulty"),blank(row.get("topic")),blank(row.get("imageUrl")),blank(row.get("audioUrl")),
          "PUBLISHED",json.readTree(row.get("correctAnswerJson")),json.readTree(row.get("optionsJson")),
          blank(row.get("promptVi")),blank(row.get("explanationVi")));
      long id=existing.containsKey(key)?existing.get(key).id():questions.create(value,author);
      if(existing.containsKey(key))questions.edit(id,value);
      identities.put(name,"QUESTION",key,id,null);ids.put(key,id);
    }
    Map<Long,List<Long>> desired=new HashMap<>();
    for(var row:book.rows("QUESTIONS")) {
      long quiz=quizzesByKey.get(row.get("quizKey"));long question=ids.get(row.get("questionKey"));
      quizzes.addQuestion(quiz,new ContentRequests.QuizQuestion(question,new BigDecimal(row.get("points"))));
      desired.computeIfAbsent(quiz,k->new ArrayList<>()).add(question);
    }
    for(var entry:desired.entrySet()) {
      long quiz=entry.getKey();Set<Long> wanted=new HashSet<>(entry.getValue());
      for(var linked:db.rows("SELECT question_id FROM quiz_questions WHERE quiz_id=?",quiz)) {
        long id=((Number)linked.get("questionId")).longValue();
        if(!wanted.contains(id))quizzes.removeQuestion(quiz,id);
      }
      quizzes.reorder(quiz,entry.getValue());
      quizzes.status(quiz,"PUBLISHED");
    }
    return ids;
  }

  private void upsertActivities(String name,CoursePackageWorkbookRows book,Map<String,Long> lessons,Map<String,Long> quizzesByKey) throws Exception {
    var existing=identities.entities(name,"ACTIVITY");Set<String> wanted=new HashSet<>();
    Map<Long,List<Long>> order=new LinkedHashMap<>();
    for(var row:book.rows("ACTIVITIES")) {
      String key=book.activityKey(row);
      if(!wanted.add(key))throw new IllegalStateException("Ambiguous activity identity: "+row.get("lessonKey"));
      long lesson=lessons.get(row.get("lessonKey"));
      var content=json.readTree(row.get("contentJson"));
      Long quiz=row.get("quizKey").isBlank()?null:quizzesByKey.get(row.get("quizKey"));
      boolean requiredImagePending="IMAGE".equals(row.get("activityType"))&&yes(row,"isRequired")&&content.path("pendingMedia").asBoolean(false);
      var value=new ContentRequests.Activity(row.get("activityType"),row.get("titleEn"),row.get("instructionEn"),content,
          yes(row,"isRequired"),new BigDecimal(row.get("maxScore")),requiredImagePending?"DRAFT":"PUBLISHED",
          quiz,List.of(),blank(row.get("titleVi")),blank(row.get("instructionVi")));
      long id;
      if(existing.containsKey(key)) {
        id=existing.get(key).id();
        long actualLesson=((Number)db.one("SELECT lesson_id FROM lesson_activities WHERE id=?",id).get("lessonId")).longValue();
        if(actualLesson!=lesson)throw new IllegalStateException("Activity moved to another lesson: "+key);
        if(db.count("SELECT count(*) FROM activity_progress WHERE activity_id=?",id)>0) {
          var old=db.one("SELECT * FROM lesson_activities WHERE id=?",id);
          if(!Objects.equals(old.get("activityType"),value.activityType()) || !Objects.equals(old.get("quizId"),quiz)
              || !Objects.equals(old.get("isRequired"),value.isRequired())
              || new BigDecimal(old.get("maxScore").toString()).compareTo(value.maxScore())!=0)
            throw new IllegalStateException("Activity assessment settings changed with learner progress: "+key);
          // The stable semantic key excludes media URLs; this change cannot alter assessment answers.
          db.update("UPDATE lesson_activities SET title=?,instruction=?,content_json=?,status=?,updated_at=CURRENT_TIMESTAMP WHERE id=?",
              value.title(),value.instruction(),db.encode(content),value.status(),id);
          db.update("UPDATE lesson_activities SET title_vi=?,instruction_vi=? WHERE id=?",value.titleVi(),value.instructionVi(),id);
        } else activities.edit(id,value);
      } else id=activities.create(lesson,value);
      identities.put(name,"ACTIVITY",key,id,book.activityFingerprint(row));
      order.computeIfAbsent(lesson,k->new ArrayList<>()).add(id);
    }
    for(var entry:existing.entrySet()) if(!wanted.contains(entry.getKey()))
      db.update("UPDATE lesson_activities SET status='ARCHIVED' WHERE id=?",entry.getValue().id());
    for(var entry:order.entrySet()) {
      long lesson=entry.getKey();var desired=entry.getValue();
      var all=db.rows("SELECT id,status FROM lesson_activities WHERE lesson_id=? ORDER BY order_index",lesson);
      Set<Long> known=new HashSet<>(desired);
      for(var item:all) {long id=((Number)item.get("id")).longValue();if(!known.contains(id)) {
        if(!"ARCHIVED".equals(item.get("status"))) {
          db.update("UPDATE lesson_activities SET status='ARCHIVED', updated_at=CURRENT_TIMESTAMP WHERE id=?",id);
        }
        desired.add(id);
      }}
      activities.reorder(lesson,desired);
    }
  }

  private void archiveRemovedLessons(String name,Collection<String> retained) {
    Set<String> keep=new HashSet<>(retained);
    for(var entry:identities.entities(name,"LESSON").entrySet()) if(!keep.contains(entry.getKey()))
      db.update("UPDATE lessons SET publication_status='ARCHIVED', published=false, updated_at=CURRENT_TIMESTAMP WHERE id=?",entry.getValue().id());
  }

  private void archiveRemoved(String name,String type,Collection<String> retained,String table,String statusColumn) {
    Set<String> keep=new HashSet<>(retained);
    for(var entry:identities.entities(name,type).entrySet()) if(!keep.contains(entry.getKey()))
      db.update("UPDATE "+table+" SET "+statusColumn+"='ARCHIVED' WHERE id=?",entry.getValue().id());
  }
  private static String blank(String value) {return value==null||value.isBlank()?null:value;}
  private static boolean yes(Map<String,String> row,String key) {return "true".equalsIgnoreCase(row.get(key));}
  private static int integer(Map<String,String> row,String key) {return Integer.parseInt(row.get(key));}
  private static Integer optionalInt(Map<String,String> row,String key) {return row.get(key).isBlank()?null:integer(row,key);}
}
