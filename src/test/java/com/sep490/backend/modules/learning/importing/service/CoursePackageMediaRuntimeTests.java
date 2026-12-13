package com.sep490.backend.modules.learning.importing.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.modules.learning.importing.controller.CoursePackageMediaController;
import com.sep490.backend.modules.learning.authoring.service.ActivityService;
import com.sep490.backend.modules.learning.authoring.service.CourseContentService;
import com.sep490.backend.modules.learning.authoring.service.CourseReviewService;
import com.sep490.backend.modules.learning.authoring.dto.ContentRequests;
import com.sep490.backend.modules.learning.lesson.service.ActivityProgressService;
import com.sep490.backend.modules.learning.quiz.service.QuestionScoring;
import com.sep490.backend.modules.learning.shared.repository.ContentStore;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.URI;
import java.net.http.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.Sheet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import com.sep490.backend.modules.learning.quiz.service.QuizService;
import com.sep490.backend.modules.learning.quiz.service.QuestionBankService;

class CoursePackageMediaRuntimeTests {
  @Test void finalAssessmentUsesMarkedWorkbookQuizAndPreservesAttempts() throws Exception {
    byte[] workbook=Files.readAllBytes(Path.of("course-packages/Nen_tang_Bac_1_A1_Am_va_chu_tieng_Viet/Nen_tang_Bac_1_A1_Am_va_chu_tieng_Viet.xlsx"));
    var db=mock(ContentStore.class);
    var identities=mock(CoursePackageEntityMap.class);
    var quizzes=mock(QuizService.class);
    var publisher=new CoursePackagePublisher(db,mock(CourseContentService.class),mock(CourseReviewService.class),identities,
        quizzes,mock(QuestionBankService.class),new ObjectMapper());
    when(identities.entities("package","QUIZ")).thenReturn(Map.of("QF",new CoursePackageEntityMap.Entity(202L,null)));
    when(identities.entities("package","LESSON")).thenReturn(Map.of("L12",new CoursePackageEntityMap.Entity(301L,null)));
    when(db.one("SELECT course_id,quiz_type FROM quizzes WHERE id=?",202L))
        .thenReturn(Map.of("courseId",42L,"quizType","COURSE"));
    assertEquals(202L,publisher.finalQuizId("package",42L,workbook));
    assertThrows(IllegalStateException.class,()->publisher.finalQuizId("package",43L,workbook));

    var legacy=new HashMap<String,Object>();
    legacy.put("lessonId",null);
    when(db.one("SELECT * FROM quizzes WHERE id=?",202L)).thenReturn(legacy);
    when(db.count("SELECT count(*) FROM quiz_attempts WHERE quiz_id=?",202L)).thenReturn(2L);
    publisher.repairFinalLesson("package",202L,workbook);
    verify(quizzes,never()).edit(anyLong(),any());
  }

  @Test void finalAssessmentWithoutAttemptsGetsWorkbookLessonOnSameQuizId() throws Exception {
    byte[] workbook=Files.readAllBytes(Path.of("course-packages/Nen_tang_Bac_1_A1_Am_va_chu_tieng_Viet/Nen_tang_Bac_1_A1_Am_va_chu_tieng_Viet.xlsx"));
    var db=mock(ContentStore.class);
    var identities=mock(CoursePackageEntityMap.class);
    var quizzes=mock(QuizService.class);
    var publisher=new CoursePackagePublisher(db,mock(CourseContentService.class),mock(CourseReviewService.class),identities,
        quizzes,mock(QuestionBankService.class),new ObjectMapper());
    when(identities.entities("package","LESSON")).thenReturn(Map.of("L12",new CoursePackageEntityMap.Entity(301L,null)));
    var legacy=new HashMap<String,Object>();
    legacy.put("lessonId",null);legacy.put("courseId",42L);legacy.put("title","Final");
    legacy.put("passingScore",70);legacy.put("randomizeQuestions",true);
    when(db.one("SELECT * FROM quizzes WHERE id=?",202L)).thenReturn(legacy);
    publisher.repairFinalLesson("package",202L,workbook);
    verify(quizzes).edit(eq(202L),argThat((ContentRequests.Quiz q)->q.lessonId()==301L && q.courseId()==42L));
  }
  @Configuration(proxyBeanMethods=false)
  @Import({CoursePackageInitializer.class,CoursePackageMediaProcessor.class,WikimediaPhotoResolver.class,
      CoursePackageImportTransaction.class,CoursePackageMediaRepair.class,CoursePackageEntityMap.class,CoursePackageIdentityMigration.class,
      CoursePackageDraftUpdater.class,CoursePackagePublisher.class,CoursePackageMediaController.class})
  static class PackageConfiguration {}
  private static final String ORIGINAL="https://upload.wikimedia.org/wikipedia/commons/4/44/Market_Hanoi_-_Fruits_and_Vegetables.jpg";
  private static final String PAGE="https://commons.wikimedia.org/wiki/File:Market_Hanoi_-_Fruits_and_Vegetables.jpg";
  private static final String THUMB="https://thumb.wikimedia.org/wikipedia/commons/thumb/4/44/Market_Hanoi_-_Fruits_and_Vegetables.jpg/1024px-Market_Hanoi_-_Fruits_and_Vegetables.jpg";
  @TempDir Path temp;

  @Test void importerAndMediaBeansStartWithoutDatabaseOrExternalNetwork() {
    new ApplicationContextRunner().withUserConfiguration(PackageConfiguration.class)
        .withBean(ObjectMapper.class,ObjectMapper::new)
        .withBean(ContentStore.class,()->mock(ContentStore.class))
        .withBean(CourseWorkbookService.class,()->mock(CourseWorkbookService.class))
        .withBean(CourseContentService.class,()->mock(CourseContentService.class))
        .withBean(CourseReviewService.class,()->mock(CourseReviewService.class))
        .withBean(ActivityService.class,()->mock(ActivityService.class))
        .withBean(QuizService.class,()->mock(QuizService.class))
        .withBean(QuestionBankService.class,()->mock(QuestionBankService.class))
        .run(context->{
          assertNull(context.getStartupFailure());
          assertNotNull(context.getBean(CoursePackageInitializer.class));
          assertNotNull(context.getBean(CoursePackageMediaRepair.class));
          assertNotNull(context.getBean(WikimediaPhotoResolver.class));
        });
  }

  @Test void oversizedCommonsOriginalUsesOfficialThumbnailAndServesIt() throws Exception {
    HttpClient http=mock(HttpClient.class);
    byte[] image=jpeg();
    String metadata="{\"query\":{\"pages\":{\"123\":{\"imageinfo\":[{\"url\":\""+ORIGINAL+"\",\"thumburl\":\""+THUMB+"\",\"mime\":\"image/jpeg\",\"thumbmime\":\"image/jpeg\",\"size\":9164554,\"extmetadata\":{\"Artist\":{\"value\":\"Bo.botones\"},\"LicenseShortName\":{\"value\":\"CC BY-SA 4.0\"},\"LicenseUrl\":{\"value\":\"https://creativecommons.org/licenses/by-sa/4.0/\"}}}]}}}}";
    doAnswer(call -> {
      HttpRequest request=call.getArgument(0);
      boolean api=request.uri().getHost().equals("commons.wikimedia.org");
      @SuppressWarnings("unchecked") HttpResponse<InputStream> response=mock(HttpResponse.class);
      when(response.statusCode()).thenReturn(200);
      when(response.headers()).thenReturn(HttpHeaders.of(Map.of("Content-Type",List.of(api?"application/json":"image/jpeg")),(a,b)->true));
      when(response.body()).thenReturn(new ByteArrayInputStream(api?metadata.getBytes(java.nio.charset.StandardCharsets.UTF_8):image));
      return response;
    }).when(http).send(any(HttpRequest.class),any());
    var resolver=new WikimediaPhotoResolver(new ObjectMapper(),http,host->true);
    ReflectionTestUtils.setField(resolver,"cache",temp);
    var result=resolver.resolve(ORIGINAL,PAGE);
    assertEquals("RESOLVED",result.status(),result.error());
    assertTrue(result.resolvedUrl().startsWith("/media/package-cache/"));
    assertEquals(1,resolver.downloadedCount());
    verify(http,times(2)).send(any(HttpRequest.class),any());
    var controller=new CoursePackageMediaController();
    ReflectionTestUtils.setField(controller,"cache",temp);
    var request=new MockHttpServletRequest("GET",result.resolvedUrl());
    request.setRequestURI(result.resolvedUrl());
    var served=controller.media(request);
    assertEquals(HttpStatus.OK,served.getStatusCode());
    assertEquals("image/jpeg",served.getHeaders().getContentType().toString());
    assertTrue(served.getBody().exists());
    MockMvcBuilders.standaloneSetup(controller).build().perform(get(result.resolvedUrl()))
        .andExpect(status().isOk()).andExpect(content().contentType("image/jpeg"));
    resolver.resolve(ORIGINAL,PAGE);
    assertEquals(1,resolver.downloadedCount(),"cached file must not download twice");
  }

  @Test void wikimediaRateLimitStaysPendingWithoutImmediateRetryStorm() throws Exception {
    HttpClient http=mock(HttpClient.class);
    @SuppressWarnings("unchecked") HttpResponse<InputStream> response=mock(HttpResponse.class);
    when(response.statusCode()).thenReturn(429);
    when(response.headers()).thenReturn(HttpHeaders.of(Map.of("Retry-After",List.of("120")),(a,b)->true));
    when(response.body()).thenAnswer(call->new ByteArrayInputStream(new byte[0]));
    doReturn(response).when(http).send(any(HttpRequest.class),any());
    var resolver=new WikimediaPhotoResolver(new ObjectMapper(),http,host->true);
    assertEquals("PENDING_VERIFICATION",resolver.resolve(ORIGINAL,PAGE).status());
    assertEquals("PENDING_VERIFICATION",resolver.resolve(ORIGINAL,PAGE).status());
    verify(http,times(1)).send(any(HttpRequest.class),any());
  }

  @Test void nestedIllustrationsKeepOrderAndPendingItemsRemainRetryable() throws Exception {
    Path packageDir=Path.of("course-packages/Nen_tang_Bac_1_A1_Am_va_chu_tieng_Viet");
    Path book;
    try(var files=Files.list(packageDir)){book=files.filter(p->p.toString().endsWith(".xlsx")).findFirst().orElseThrow();}
    var resolver=mock(WikimediaPhotoResolver.class);
    when(resolver.resolve(anyString(),anyString())).thenAnswer(call -> {
      String source=call.getArgument(0);
      return source.equals(ORIGINAL)
          ? WikimediaPhotoResolver.Resolution.pending(PAGE,"HTTP 429")
          : new WikimediaPhotoResolver.Resolution("RESOLVED","/media/package-cache/example.img",call.getArgument(1),"Author","CC BY-SA 4.0","https://creativecommons.org/licenses/by-sa/4.0/",null);
    });
    var db=mock(ContentStore.class);
    when(db.rows(anyString(),any())).thenReturn(List.of());
    var processor=new CoursePackageMediaProcessor(resolver,new ObjectMapper(),db);
    ReflectionTestUtils.setField(processor,"cache",temp);
    var prepared=processor.prepare(packageDir,Files.readAllBytes(book));
    assertTrue(prepared.pending());
    try(var workbook=new XSSFWorkbook(new ByteArrayInputStream(prepared.workbook()))) {
      assertTrue(workbook.getSheet("COURSE").getRow(1).getCell(10).getStringCellValue().startsWith("/media/package-cache/"));
      var sheet=workbook.getSheet("ACTIVITIES");int contexts=0;
      int activities=0;
      for(int i=1;i<=sheet.getLastRowNum();i++) {
        var row=sheet.getRow(i);if(row==null)continue;activities++;
        if(Set.of("VOCABULARY","FLASHCARD").contains(row.getCell(1).getStringCellValue()))
          assertFalse(row.getCell(6).getStringCellValue().contains("imageUrl"));
        if(!"Khám phá bối cảnh".equals(row.getCell(3).getStringCellValue()))continue;
        contexts++;
        var content=new ObjectMapper().readTree(row.getCell(6).getStringCellValue());
        assertTrue(content.path("illustrations").isArray());
        assertFalse(content.path("illustrations").isEmpty());
        for(var image:content.path("illustrations"))assertFalse(image.path("captionVi").asText().isBlank());
        if("L09".equals(row.getCell(0).getStringCellValue())) {
          assertTrue(content.path("pendingMedia").asBoolean());
          assertEquals("",content.path("illustrations").get(0).path("imageUrl").asText());
        }
      }
      assertEquals(12,contexts);
      assertEquals(202,activities);
      var questionSheet=workbook.getSheet("QUESTIONS");boolean foundOption=false;
      for(int i=1;i<=questionSheet.getLastRowNum();i++) {
        var row=questionSheet.getRow(i);if(row==null)continue;
        var options=new ObjectMapper().readTree(row.getCell(9).getStringCellValue());
        for(var option:options)if(option.path("imageUrl").asText().startsWith("/media/package-cache/"))foundOption=true;
      }
      assertTrue(foundOption,"question option images must be mapped");
    }
  }

  @Test void unchangedPackageWithPendingMediaRunsUpdateWithoutCreatingAnotherCourse() throws Exception {
    Path root=Files.createDirectory(temp.resolve("packages"));
    Path dir=Files.createDirectory(root.resolve("course"));
    Path source;
    try(var files=Files.list(Path.of("course-packages/Nen_tang_Bac_1_A1_Am_va_chu_tieng_Viet")))
      {source=files.filter(p->p.toString().endsWith(".xlsx")).findFirst().orElseThrow();}
    Files.copy(source,dir.resolve("course.xlsx"));
    var db=mock(ContentStore.class);
    var checksum=CoursePackageInitializer.class.getDeclaredMethod("checksum",Path.class);
    checksum.setAccessible(true);
    String sameChecksum=(String)checksum.invoke(null,dir);
    when(db.rows(eq("SELECT checksum,status,course_id FROM course_package_imports WHERE package_name=?"),eq("course")))
        .thenReturn(List.of(Map.of("checksum",sameChecksum,"status","MEDIA_PENDING","courseId",42L)));
    when(db.rows(startsWith("SELECT id FROM users"),eq("content@holavietnamese.com")))
        .thenReturn(List.of(Map.of("id",7L)));
    var workbook=mock(CourseWorkbookService.class);
    when(workbook.validateForUpdate(any(),eq("course.xlsx"))).thenReturn(Map.of("valid",true));
    var processor=mock(CoursePackageMediaProcessor.class);
    var prepared=new CoursePackageMediaProcessor.Prepared(Files.readAllBytes(source),List.of());
    when(processor.prepare(eq(dir),any())).thenReturn(prepared);
    var transaction=mock(CoursePackageImportTransaction.class);
    var initializer=new CoursePackageInitializer(workbook,transaction,processor,db);
    ReflectionTestUtils.setField(initializer,"root",root);
    ReflectionTestUtils.setField(initializer,"enabled",true);
    ReflectionTestUtils.setField(initializer,"authorEmail","content@holavietnamese.com");
    initializer.run(new DefaultApplicationArguments(new String[0]));
    verify(transaction).repairPending(eq("course"),eq(42L),same(prepared));
    verify(transaction,never()).updateDraft(anyString(),anyString(),anyLong(),any(),anyLong());
    verify(transaction,never()).importDraft(anyString(),anyString(),any(),anyString(),anyLong());
  }

  @Test void learnerApiKeepsNestedIllustrationsAndTheirPlacement() throws Exception {
    var service=new ActivityService(mock(ContentStore.class),mock(ActivityProgressService.class),
        mock(CourseContentService.class),mock(QuestionScoring.class));
    var json=new ObjectMapper();
    var content=json.readTree("{\"textVi\":\"Chợ Hà Nội\",\"illustrations\":[{\"imageUrl\":\"/media/package-cache/photo.img\",\"placement\":\"inline\",\"captionVi\":\"Chợ rau quả Hà Nội\",\"captionEn\":\"Hanoi market\"}]}");
    var safe=(com.fasterxml.jackson.databind.JsonNode)ReflectionTestUtils.invokeMethod(service,"safeContent","TEXT",content);
    assertEquals(1,safe.path("illustrations").size());
    assertEquals("/media/package-cache/photo.img",safe.path("illustrations").get(0).path("imageUrl").asText());
    assertEquals("inline",safe.path("illustrations").get(0).path("placement").asText());
    assertEquals("Hanoi market",safe.path("illustrations").get(0).path("captionEn").asText());
  }

  @Test void pendingRepairUpdatesNestedUrlsWithoutReplacingActivityOrQuestionIds() throws Exception {
    var mapper=new ObjectMapper();
    String original="{\"illustrations\":[{\"imageUrl\":\"\",\"placement\":\"inline\",\"captionVi\":\"Chợ Hà Nội\"}],\"pendingMedia\":true}";
    String resolved="{\"illustrations\":[{\"imageUrl\":\"/media/package-cache/market.img\",\"placement\":\"inline\",\"captionVi\":\"Chợ Hà Nội\"}]}";
    byte[] workbook;
    try(var w=new XSSFWorkbook();var out=new ByteArrayOutputStream()) {
      sheet(w,"COURSE",new String[]{"code","coverUrl"},new String[]{"BV-A1-00","/media/package-cache/cover.img"});
      sheet(w,"ACTIVITIES",new String[]{"lessonKey","activityType","quizKey","contentJson"},
          new String[]{"L09","TEXT","",resolved});
      sheet(w,"QUESTIONS",new String[]{"questionKey","imageUrl","optionsJson"},
          new String[]{"X1","/media/package-cache/question.img","[{\"id\":\"a\",\"imageUrl\":\"/media/package-cache/option.img\"}]"});
      w.write(out);workbook=out.toByteArray();
    }
    String key=CoursePackageWorkbookRows.read(workbook,mapper).activityKey(
        CoursePackageWorkbookRows.read(workbook,mapper).rows("ACTIVITIES").getFirst());
    var db=mock(ContentStore.class);
    when(db.one(startsWith("SELECT code FROM courses"),eq(42L))).thenReturn(Map.of("code","BV-A1-00"));
    when(db.one(startsWith("SELECT content_json,status FROM lesson_activities"),eq(9L)))
        .thenReturn(Map.of("contentJson",original,"status","DRAFT"));
    Map<String,Object> question=new HashMap<>();
    question.put("questionType","IMAGE_SELECTION");question.put("prompt","Select the image");
    question.put("explanation","");question.put("difficulty","EASY");question.put("topic",null);
    question.put("imageUrl","");question.put("audioUrl",null);question.put("status","PUBLISHED");
    question.put("correctAnswerJson","{\"optionIds\":[\"a\"]}");
    question.put("optionsSnapshotJson","[{\"id\":\"a\",\"imageUrl\":\"\"}]");
    when(db.one(startsWith("SELECT q.*,v.correct_answer_json"),eq(11L))).thenReturn(question);
    when(db.json(any())).thenAnswer(call->mapper.readTree(call.getArgument(0).toString()));
    when(db.encode(any())).thenAnswer(call->mapper.writeValueAsString(call.getArgument(0)));
    when(db.update(startsWith("UPDATE courses"),any(),any(),any())).thenReturn(1);
    var ids=mock(CoursePackageEntityMap.class);
    when(ids.entities("package","ACTIVITY")).thenReturn(Map.of(key,new CoursePackageEntityMap.Entity(9L,null)));
    when(ids.entities("package","QUESTION")).thenReturn(Map.of("X1",new CoursePackageEntityMap.Entity(11L,null)));
    var bank=mock(com.sep490.backend.modules.learning.quiz.service.QuestionBankService.class);
    int changes=new CoursePackageMediaRepair(db,ids,bank,mapper).repair("package",42L,workbook);
    assertEquals(3,changes);
    verify(db).update(startsWith("UPDATE lesson_activities SET content_json="),any(),eq("PUBLISHED"),eq(9L));
    verify(bank).edit(eq(11L),any());
  }

  @Test void autoPublishPublishesInDependencyOrderAndLinksFinalAssessment() throws Exception {
    var db=mock(ContentStore.class);
    var courses=mock(CourseContentService.class);
    var quizzes=mock(QuizService.class);
    var bank=mock(QuestionBankService.class);
    var mapper=new ObjectMapper();

    // No broken required image activities or IMAGE_SELECTION questions
    when(db.rows(contains("FROM lesson_activities a"),eq(42L))).thenReturn(List.of(
        Map.of("id",101L,"lessonCode","BV-A1-00-L01","activityType","TEXT","isRequired",true,"contentJson","{\"pendingMedia\":true}")));
    when(db.rows(contains("AND q.question_type='IMAGE_SELECTION'"),eq(42L))).thenReturn(List.of());
    when(db.count(contains("FROM lessons WHERE course_id=? AND publication_status<>'ARCHIVED'"),eq(42L))).thenReturn(12L);
    when(db.rows(contains("AND q.status='DRAFT'"),eq(42L))).thenReturn(List.of());
    when(db.rows(contains("SELECT id, quiz_type, status FROM quizzes"),eq(42L))).thenReturn(List.of(
        Map.of("id",201L,"quizType","LESSON","status","DRAFT"),
        Map.of("id",202L,"quizType","COURSE","status","DRAFT")));
    Map<String,Object> courseRow=new HashMap<>();
    courseRow.put("status","DRAFT");
    courseRow.put("finalAssessmentQuizId",null);
    when(db.one(eq("SELECT status, final_assessment_quiz_id FROM courses WHERE id=?"),eq(42L))).thenReturn(courseRow);
    when(db.rows(contains("SELECT id, publication_status, published FROM lessons"),eq(42L))).thenReturn(List.of(
        Map.of("id",301L,"publicationStatus","DRAFT","published",false)));

    var publisher=new CoursePackagePublisher(db,courses,mock(CourseReviewService.class),mock(CoursePackageEntityMap.class),quizzes,bank,mapper);
    var result=publisher.publishIfEligible("BV-A1-00",42L,null);

    assertTrue(result.published(),()->"Unexpected blockers: "+result.blockers());
    assertTrue(result.blockers().isEmpty());
    var inOrder=inOrder(quizzes,courses);
    inOrder.verify(quizzes).status(201L,"PUBLISHED");
    inOrder.verify(quizzes).status(202L,"PUBLISHED");
    inOrder.verify(courses).lessonStatus(301L,"PUBLISHED");
    inOrder.verify(courses).status(42L,"PUBLISHED");
  }

  @Test void autoPublishBlocksWhenRequiredImageActivityMissingResolvedImage() throws Exception {
    var db=mock(ContentStore.class);
    var courses=mock(CourseContentService.class);
    var quizzes=mock(QuizService.class);
    var bank=mock(QuestionBankService.class);
    var mapper=new ObjectMapper();

    when(db.rows(contains("FROM lesson_activities a"),eq(42L))).thenReturn(List.of(
        Map.of("id",101L,"lessonCode","BV-A1-00-L01","activityType","IMAGE","isRequired",true,"contentJson","{\"imageUrl\":\"\",\"pendingMedia\":true}")));
    when(db.rows(contains("AND q.question_type='IMAGE_SELECTION'"),eq(42L))).thenReturn(List.of());
    when(db.count(contains("FROM lessons WHERE course_id=? AND publication_status<>'ARCHIVED'"),eq(42L))).thenReturn(1L);

    var publisher=new CoursePackagePublisher(db,courses,mock(CourseReviewService.class),mock(CoursePackageEntityMap.class),quizzes,bank,mapper);
    var result=publisher.publishIfEligible("BV-A1-00",42L,null);

    assertFalse(result.published());
    assertEquals(1,result.blockers().size());
    assertTrue(result.blockers().getFirst().contains("Required IMAGE activity missing resolved image"));
    verify(courses,never()).status(anyLong(),anyString());
  }

  @Test void unchangedCompletePackageStillPublishesPreviouslyImportedDraftCourse() throws Exception {
    Path root=Files.createDirectory(temp.resolve("packages-draft-pub"));
    Path dir=Files.createDirectory(root.resolve("course"));
    Path source;
    try(var files=Files.list(Path.of("course-packages/Nen_tang_Bac_1_A1_Am_va_chu_tieng_Viet")))
      {source=files.filter(p->p.toString().endsWith(".xlsx")).findFirst().orElseThrow();}
    Files.copy(source,dir.resolve("course.xlsx"));
    var db=mock(ContentStore.class);
    var checksum=CoursePackageInitializer.class.getDeclaredMethod("checksum",Path.class);
    checksum.setAccessible(true);
    String sameChecksum=(String)checksum.invoke(null,dir);

    when(db.rows(eq("SELECT checksum,status,course_id FROM course_package_imports WHERE package_name=?"),eq("course")))
        .thenReturn(List.of(Map.of("checksum",sameChecksum,"status","COMPLETE","courseId",42L)));
    when(db.rows(eq("SELECT status FROM courses WHERE id=?"),eq(42L)))
        .thenReturn(List.of(Map.of("status","DRAFT")));
    when(db.rows(startsWith("SELECT id FROM users"),eq("content@holavietnamese.com")))
        .thenReturn(List.of(Map.of("id",7L)));
    var workbook=mock(CourseWorkbookService.class);
    when(workbook.validateForUpdate(any(),eq("course.xlsx"))).thenReturn(Map.of("valid",true));
    var processor=mock(CoursePackageMediaProcessor.class);
    var prepared=new CoursePackageMediaProcessor.Prepared(Files.readAllBytes(source),List.of());
    when(processor.prepare(eq(dir),any())).thenReturn(prepared);
    var transaction=mock(CoursePackageImportTransaction.class);
    var initializer=new CoursePackageInitializer(workbook,transaction,processor,db);
    ReflectionTestUtils.setField(initializer,"root",root);
    ReflectionTestUtils.setField(initializer,"enabled",true);
    ReflectionTestUtils.setField(initializer,"autoPublish",true);
    ReflectionTestUtils.setField(initializer,"authorEmail","content@holavietnamese.com");

    initializer.run(new DefaultApplicationArguments(new String[0]));

    verify(transaction).repairAndPublish(eq("course"),eq(42L),same(prepared),eq(true));
    verify(transaction,never()).importPackage(anyString(),anyString(),any(),anyString(),anyLong(),anyBoolean());
  }

  @Test void existingUntrackedCourseWithMatchingCodeIsAdoptedAndSynced() throws Exception {
    Path root=Files.createDirectory(temp.resolve("packages-adopt"));
    Path dir=Files.createDirectory(root.resolve("course"));
    Path source;
    try(var files=Files.list(Path.of("course-packages/Nen_tang_Bac_1_A1_Am_va_chu_tieng_Viet")))
      {source=files.filter(p->p.toString().endsWith(".xlsx")).findFirst().orElseThrow();}
    Files.copy(source,dir.resolve("course.xlsx"));
    var db=mock(ContentStore.class);

    when(db.rows(eq("SELECT checksum,status,course_id FROM course_package_imports WHERE package_name=?"),eq("course")))
        .thenReturn(List.of());
    when(db.rows(eq("SELECT id FROM courses WHERE code=? LIMIT 1"),eq("BV-A1-00")))
        .thenReturn(List.of(Map.of("id",2L)));
    when(db.rows(startsWith("SELECT id FROM users"),eq("content@holavietnamese.com")))
        .thenReturn(List.of(Map.of("id",7L)));
    var workbook=mock(CourseWorkbookService.class);
    when(workbook.validateForUpdate(any(),eq("course.xlsx"))).thenReturn(Map.of("valid",true));
    var processor=mock(CoursePackageMediaProcessor.class);
    var prepared=new CoursePackageMediaProcessor.Prepared(Files.readAllBytes(source),List.of());
    when(processor.prepare(eq(dir),any())).thenReturn(prepared);
    var transaction=mock(CoursePackageImportTransaction.class);
    var initializer=new CoursePackageInitializer(workbook,transaction,processor,db);
    ReflectionTestUtils.setField(initializer,"root",root);
    ReflectionTestUtils.setField(initializer,"enabled",true);
    ReflectionTestUtils.setField(initializer,"autoPublish",true);
    ReflectionTestUtils.setField(initializer,"authorEmail","content@holavietnamese.com");

    initializer.run(new DefaultApplicationArguments(new String[0]));

    verify(transaction).adoptAndSync(eq("course"),anyString(),eq(2L),same(prepared),eq(7L),eq(true));
    verify(transaction,never()).importPackage(anyString(),anyString(),any(),anyString(),anyLong(),anyBoolean());
  }

  private static void sheet(XSSFWorkbook workbook,String name,String[] headers,String[] values) {
    Sheet sheet=workbook.createSheet(name);
    var first=sheet.createRow(0);var second=sheet.createRow(1);
    for(int i=0;i<headers.length;i++){first.createCell(i).setCellValue(headers[i]);second.createCell(i).setCellValue(values[i]);}
  }

  private static byte[] jpeg() throws Exception {
    var output=new ByteArrayOutputStream();
    assertTrue(ImageIO.write(new BufferedImage(2,2,BufferedImage.TYPE_INT_RGB),"jpg",output));
    return output.toByteArray();
  }
}
