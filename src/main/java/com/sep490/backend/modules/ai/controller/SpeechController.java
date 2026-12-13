package com.sep490.backend.modules.ai.controller;

import com.sep490.backend.modules.ai.dto.request.SpeechRequest;
import com.sep490.backend.modules.ai.service.SpeechService;
import jakarta.validation.Valid;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** Reads text that has no recorded clip, such as AI replies, with the Vietnamese voice of the lessons. */
@RestController
@RequiredArgsConstructor
public class SpeechController {
    private final SpeechService speech;

    @PostMapping("/api/ai/speech")
    public ResponseEntity<byte[]> speak(@Valid @RequestBody SpeechRequest request, Principal principal) {
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("audio/mpeg"))
                .cacheControl(CacheControl.noStore())
                .body(speech.speak(principal.getName(), request.text()));
    }
}
