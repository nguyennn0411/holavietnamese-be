package com.sep490.backend.modules.ai.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Cài đặt AI trả về FE.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiSettingResponse {
    private String activeModel;
    private List<Map<String, Object>> allowedModels;
    private String systemPromptVersion;
    private String systemPrompt;
    private List<Map<String, Object>> promptVersionsHistory;
    private Map<String, Object> limits;
    private Map<String, Object> security;
    private List<String> enabledModes;
    private Boolean apiKeyConfigured;
    private String apiKeyMasked;
    private List<String> contextOptions;
    private Boolean moderationEnabled;
    private String updatedAt;
}
