package com.sep490.backend.modules.ai.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Tin nhắn AI trả về FE.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiMessageResponse {
    private String id;
    private String sender; // 'user' or 'ai'
    private String name;
    private String avatar;
    private String text;
    private String translation;
    private String explanation;
    private String nativeAlternative;
    private String culturalNote;
    private String grammarCorrection;
    private String feedbackJson;
    private java.util.List<java.util.Map<String, String>> savedWords;
    private LocalDateTime timestamp;
    // Roleplay only: objective ids the learner has completed so far in this session.
    private java.util.List<String> completedTasks;
    // Roleplay only: up to two { text, meaning } hints for the next unfinished objective.
    private java.util.List<java.util.Map<String, String>> suggestions;
}
