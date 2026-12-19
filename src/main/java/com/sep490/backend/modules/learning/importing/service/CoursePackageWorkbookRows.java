/**
 * Hàm đọc dòng trong workbook của gói khóa học.
 */
package com.sep490.backend.modules.learning.importing.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/** Read only view of the Course Studio workbook; no parallel import implementation. */
final class CoursePackageWorkbookRows {
  private final Map<String,List<Map<String,String>>> sheets;
  private final ObjectMapper json;
  private CoursePackageWorkbookRows(Map<String,List<Map<String,String>>> sheets,ObjectMapper json) {
    this.sheets=sheets;this.json=json;
  }
  static CoursePackageWorkbookRows read(byte[] bytes,ObjectMapper json) throws Exception {
    Map<String,List<Map<String,String>>> sheets=new HashMap<>();
    try(var workbook=new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
      for(Sheet sheet:workbook) {
        Row header=sheet.getRow(0);if(header==null)continue;
        Map<String,Integer> positions=new LinkedHashMap<>();
        for(Cell cell:header)positions.put(cell.getStringCellValue(),cell.getColumnIndex());
        List<Map<String,String>> rows=new ArrayList<>();
        for(int i=1;i<=sheet.getLastRowNum();i++) {
          Row source=sheet.getRow(i);if(source==null)continue;
          Map<String,String> row=new HashMap<>();boolean present=false;
          for(var entry:positions.entrySet()) {
            Cell cell=source.getCell(entry.getValue());
            String value=cell==null?"":new DataFormatter().formatCellValue(cell).strip();
            row.put(entry.getKey(),value);present|=!value.isBlank();
          }
          if(present)rows.add(row);
        }
        sheets.put(sheet.getSheetName(),rows);
      }
    }
    return new CoursePackageWorkbookRows(sheets,json);
  }
  List<Map<String,String>> rows(String sheet) {return sheets.getOrDefault(sheet,List.of());}
  Map<String,String> course() {return rows("COURSE").getFirst();}
  String activityKey(Map<String,String> row) {return activityKey(row,MEDIA_FIELDS);}
  /**
   * Identity without correctable wording: the pronunciation, and for exercises also the option labels and
   * explanations. The prompt, option ids and correct answer still have to be the same.
   */
  String activityKeyIgnoringWording(Map<String,String> row) {
    Set<String> ignored=new HashSet<>(MEDIA_FIELDS);ignored.add("pronunciation");
    try {
      if(json.readTree(row.get("contentJson")).hasNonNull("correctAnswer"))
        ignored.addAll(Set.of("textVi","textEn","explanationVi","explanationEn"));
    } catch(Exception ex) {throw new IllegalArgumentException("Invalid activity JSON",ex);}
    return activityKey(row,ignored);
  }
  private String activityKey(Map<String,String> row,Set<String> ignored) {
    try {
      JsonNode content=json.readTree(row.get("contentJson"));
      String semantic=json.writeValueAsString(strip(content,ignored));
      return hash(row.get("lessonKey")+"\u001f"+row.get("activityType")+"\u001f"
          +row.getOrDefault("quizKey","")+"\u001f"+semantic);
    } catch(Exception ex) {throw new IllegalArgumentException("Invalid activity JSON",ex);}
  }
  String activityFingerprint(Map<String,String> row) {
    return hash(row.get("activityType")+"\u001f"+row.get("contentJson")+"\u001f"
        +row.getOrDefault("isRequired","")+"\u001f"+row.getOrDefault("maxScore",""));
  }
  private static final Set<String> MEDIA_FIELDS=Set.of("imageUrl","audioUrl","videoUrl","embedUrl","pendingMedia","pendingFile");
  private JsonNode strip(JsonNode source,Set<String> ignored) {
    if(source.isObject()) {
      ObjectNode result=json.createObjectNode();
      source.fields().forEachRemaining(e->{
        if(!ignored.contains(e.getKey()))
          result.set(e.getKey(),strip(e.getValue(),ignored));
      });
      return result;
    }
    if(source.isArray()) {ArrayNode result=json.createArrayNode();source.forEach(v->result.add(strip(v,ignored)));return result;}
    return source;
  }
  static String hash(String value) {
    try {return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));}
    catch(Exception ex) {throw new IllegalStateException(ex);}
  }
}
