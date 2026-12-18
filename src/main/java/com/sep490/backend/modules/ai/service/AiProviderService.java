package com.sep490.backend.modules.ai.service;
import com.sep490.backend.modules.ai.client.GeminiApiClient;
import com.sep490.backend.modules.ai.client.OpenAiApiClient;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Chọn nhà cung cấp AI (Gemini / OpenAI) theo mô hình và chuyển tiếp lời gọi.
 */
@Service
@RequiredArgsConstructor
public class AiProviderService {

    private final GeminiApiClient geminiApiClient;
    private final OpenAiApiClient openAiApiClient;

    /**
     * Khi đặt AI_FORCE_MODEL (ví dụ một model OpenRouter), mọi lời gọi AI dùng model này thay cho
     * model lưu trong ai_settings. Không ghi gì vào database, nên chỉ ảnh hưởng tới máy chủ đang chạy.
     */
    @Value("${app.ai.force-model:}")
    private String forcedModel;

    /** Gửi hội thoại nhiều lượt. */
    public GeminiApiClient.GeminiResponse generateMultiTurn(
            String systemInstruction,
            List<Map<String, Object>> contents,
            String model
    ) {
        if (forcedModel != null && !forcedModel.isBlank()) {
            model = forcedModel.trim();
        }
        if (isOpenAiModel(model)) {
            return openAiApiClient.generateMultiTurn(systemInstruction, contents, model);
        }
        return geminiApiClient.generateMultiTurn(systemInstruction, contents, model);
    }

    /** Gửi một lượt. */
    public GeminiApiClient.GeminiResponse generateContent(
            String systemInstruction,
            String userPrompt,
            String model
    ) {
        return generateMultiTurn(
                systemInstruction,
                List.of(Map.of("role", "user", "parts", List.of(Map.of("text", userPrompt)))),
                model
        );
    }

    public boolean testApiKey(String key, String model) {
        if (isOpenAiModel(model)) {
            return openAiApiClient.testApiKey(key, model);
        }
        return geminiApiClient.testApiKey(key);
    }

    public void setRuntimeApiKey(String model, String key) {
        if (isOpenAiModel(model)) {
            if (key != null && (key.trim().startsWith("AQ.") || key.trim().startsWith("AIza"))) {
                return;
            }
            openAiApiClient.setRuntimeApiKey(key);
        } else {
            if (key != null && key.trim().toLowerCase().startsWith("sk-")) {
                return;
            }
            geminiApiClient.setRuntimeApiKey(key);
        }
    }

    /** Chọn mô hình thực sự dùng. */
    public String resolveEffectiveModel(String savedModel, String savedApiKey) {
        String envDefault = geminiApiClient.getDefaultModel();
        if (envDefault != null && !envDefault.isBlank()
                && !isOpenAiModel(envDefault)
                && geminiApiClient.isApiKeyAvailable()
                && (savedModel == null || savedModel.isBlank() || "openrouter/free".equalsIgnoreCase(savedModel))) {
            return envDefault;
        }
        if (savedModel != null && !savedModel.isBlank()) {
            return savedModel;
        }
        return (envDefault != null && !envDefault.isBlank()) ? envDefault : "gemini-3.5-flash";
    }

    public boolean isApiKeyAvailable(String model) {
        return isOpenAiModel(model) ? openAiApiClient.isApiKeyAvailable() : geminiApiClient.isApiKeyAvailable();
    }

    public String getEffectiveApiKey(String model) {
        return isOpenAiModel(model) ? openAiApiClient.getEffectiveApiKey() : geminiApiClient.getEffectiveApiKey();
    }

    /** Mô hình có thuộc OpenAI không. */
    public boolean isOpenAiModel(String model) {
        if (model == null) return false;
        String normalized = model.toLowerCase();
        // Model của OpenRouter luôn có dạng "hãng/tên" (ví dụ nvidia/nemotron-3-ultra-550b-a55b:free); model Gemini thì không.
        return normalized.startsWith("gpt-")
                || normalized.contains("/")
                || normalized.startsWith("openrouter/")
                || normalized.startsWith("anthropic/")
                || normalized.startsWith("meta-llama/");
    }
}
