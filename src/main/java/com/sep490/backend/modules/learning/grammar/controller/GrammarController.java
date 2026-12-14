package com.sep490.backend.modules.learning.grammar.controller;
import com.sep490.backend.modules.learning.authoring.dto.ContentRequests;
import com.sep490.backend.modules.learning.grammar.service.GrammarService;



import jakarta.validation.Valid;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * API ngữ pháp (học viên xem; quản trị tạo/sửa/đổi trạng thái).
 */
@RestController
@RequiredArgsConstructor
public class GrammarController {
  private final GrammarService grammar;

  /** Danh sách. */
  @GetMapping("/api/grammar")
  public Object list(@RequestParam Map<String, String> p) {
    return grammar.list(p, false);
  }

  /** Chi tiết. */
  @GetMapping("/api/grammar/{id}")
  public Object detail(@PathVariable long id) {
    return grammar.detail(id, false);
  }

  /** Danh sách (quản trị). */
  @GetMapping({"/api/admin/grammar", "/api/content/grammar"})
  public Object adminList(@RequestParam Map<String, String> p) {
    return grammar.list(p, true);
  }

  /** Chi tiết (quản trị). */
  @GetMapping({"/api/admin/grammar/{id}", "/api/content/grammar/{id}"})
  public Object adminDetail(@PathVariable long id) {
    return grammar.detail(id, true);
  }

  /** Tạo. */
  @PostMapping({"/api/admin/grammar", "/api/content/grammar"})
  public Object create(@Valid @RequestBody ContentRequests.Grammar r) {
    return grammar.detail(grammar.create(r), true);
  }

  /** Sửa. */
  @PutMapping({"/api/admin/grammar/{id}", "/api/content/grammar/{id}"})
  public Object edit(@PathVariable long id, @Valid @RequestBody ContentRequests.Grammar r) {
    grammar.edit(id, r);
    return grammar.detail(id, true);
  }

  /** Đổi trạng thái. */
  @PatchMapping({"/api/admin/grammar/{id}/status", "/api/content/grammar/{id}/status"})
  public Object status(@PathVariable long id, @Valid @RequestBody ContentRequests.Status r) {
    grammar.status(id, r.status());
    return grammar.detail(id, true);
  }
}
