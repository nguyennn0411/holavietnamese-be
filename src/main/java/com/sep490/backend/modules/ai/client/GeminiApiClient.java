package com.sep490.backend.modules.ai.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * Client gọi Google Gemini API (có thử mô hình dự phòng khi lỗi).
 */
@Service
@Slf4j
public class GeminiApiClient {

    /** The learner-facing request (FE) gives up after 60s: answer, or fail, well before that. */
    private static final long TOTAL_BUDGET_MS = 50_000;
    private static final int CONNECT_TIMEOUT_MS = 8_000;
    /** Longest a single model may take before the next fallback model is tried. */
    private static final int PER_MODEL_READ_TIMEOUT_MS = 15_000;
    private static final int MIN_ATTEMPT_MS = 5_000;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final String configuredApiKey;
    private final String defaultModel;
    private final List<String> fallbackModels;
    private volatile String runtimeApiKey = null;

    public GeminiApiClient(
            @Value("${app.ai.gemini-api-key:}") String configuredApiKey,
            @Value("${app.ai.default-model:gemini-3.5-flash}") String defaultModel,
            @Value("${app.ai.gemini-fallback-models:gemini-3.5-flash-lite}") String fallbackModels,
            ObjectMapper objectMapper
    ) {
        this.restTemplate = buildRestTemplate(PER_MODEL_READ_TIMEOUT_MS);
        this.objectMapper = objectMapper;
        this.configuredApiKey = configuredApiKey != null ? configuredApiKey.trim() : "";
        this.defaultModel = defaultModel != null && !defaultModel.isBlank() ? defaultModel.trim() : "gemini-3.5-flash";
        this.fallbackModels = fallbackModels == null ? List.of() : Arrays.stream(fallbackModels.split(","))
                .map(String::trim)
                .filter(m -> m.toLowerCase(Locale.ROOT).startsWith("gemini-"))
                .toList();
    }

    private static RestTemplate buildRestTemplate(int readTimeoutMs) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(CONNECT_TIMEOUT_MS);
        factory.setReadTimeout(readTimeoutMs);
        return new RestTemplate(factory);
    }

    /** Mô hình mặc định. */
    public String getDefaultModel() {
        return defaultModel;
    }

    /** Khóa API đang dùng (khóa runtime hoặc cấu hình). */
    public String getEffectiveApiKey() {
        if (runtimeApiKey != null && !runtimeApiKey.isBlank()) {
            return runtimeApiKey.trim();
        }
        if (configuredApiKey != null && !configuredApiKey.isBlank()) {
            return configuredApiKey.trim();
        }
        String envKey = System.getenv("GEMINI_API_KEY");
        if (envKey != null && !envKey.isBlank()) {
            return envKey.trim();
        }
        String googleKey = System.getenv("GOOGLE_AI_API_KEY");
        if (googleKey != null && !googleKey.isBlank()) {
            return googleKey.trim();
        }
        String dotEnvGemini = readDotEnvKey("GEMINI_API_KEY");
        if (!dotEnvGemini.isBlank()) {
            return dotEnvGemini;
        }
        return readDotEnvKey("GOOGLE_AI_API_KEY");
    }

    private static String readDotEnvKey(String keyName) {
        try {
            java.nio.file.Path[] candidates = new java.nio.file.Path[]{
                    java.nio.file.Paths.get(".env"),
                    java.nio.file.Paths.get(System.getProperty("user.dir", "."), ".env"),
                    java.nio.file.Paths.get("..", ".env")
            };
            for (java.nio.file.Path p : candidates) {
                if (java.nio.file.Files.isRegularFile(p)) {
                    List<String> lines = java.nio.file.Files.readAllLines(p, java.nio.charset.StandardCharsets.UTF_8);
                    for (String line : lines) {
                        String trimmed = line.trim();
                        if (trimmed.startsWith(keyName + "=")) {
                            String val = trimmed.substring((keyName + "=").length()).trim();
                            if ((val.startsWith("\"") && val.endsWith("\"")) || (val.startsWith("'") && val.endsWith("'"))) {
                                val = val.substring(1, val.length() - 1);
                            }
                            if (!val.isBlank()) {
                                return val.trim();
                            }
                        }
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return "";
    }

    public boolean isApiKeyAvailable() {
        return !getEffectiveApiKey().isBlank();
    }

    /** Đặt khóa API lúc chạy. */
    public void setRuntimeApiKey(String key) {
        this.runtimeApiKey = (key != null && !key.isBlank()) ? key.trim() : null;
    }

    /** Thử khóa API. */
    public boolean testApiKey(String key) {
        if (key == null || key.isBlank()) return false;
        try {
            String probeModel = (defaultModel != null && defaultModel.toLowerCase(Locale.ROOT).startsWith("gemini-"))
                    ? defaultModel
                    : "gemini-3.5-flash";
            String url = "https://generativelanguage.googleapis.com/v1beta/models/" + probeModel + ":generateContent";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("x-goog-api-key", key.trim());
            Map<String, Object> req = Map.of(
                    "contents", List.of(Map.of("role", "user", "parts", List.of(Map.of("text", "Xin chào"))))
            );
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(req, headers);
            ResponseEntity<String> res = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
            return res.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            log.warn("Gemini API key verification failed: {}", e.getMessage());
            return false;
        }
    }

    /** Kết quả trả về từ AI. */
    public record GeminiResponse(
            String text,
            int tokensIn,
            int tokensOut,
            long latencyMs,
            boolean isLiveCall
    ) {}

    /**
     * Call Gemini GenerateContent endpoint with system instruction and user prompt.
     */
    public GeminiResponse generateContent(String systemInstruction, String userPrompt, String modelOverride) {
        List<Map<String, Object>> contents = List.of(
                Map.of("role", "user", "parts", List.of(Map.of("text", userPrompt)))
        );
        return generateMultiTurn(systemInstruction, contents, modelOverride);
    }

    /**
     * Call Gemini GenerateContent endpoint with system instruction and multi-turn contents.
     * Each content map has {"role": "user"|"model", "parts": [{"text": "..."}]}.
     */
    public GeminiResponse generateMultiTurn(
            String systemInstruction,
            List<Map<String, Object>> contents,
            String modelOverride
    ) {
        String model = (modelOverride != null && !modelOverride.isBlank() && modelOverride.toLowerCase(Locale.ROOT).startsWith("gemini-"))
                ? modelOverride
                : (defaultModel != null && defaultModel.toLowerCase(Locale.ROOT).startsWith("gemini-") ? defaultModel : "gemini-3.5-flash");
        String apiKey = getEffectiveApiKey();

        if (apiKey.isBlank()) {
            log.info("Gemini API key is not configured. Falling back to intelligent rule-based responder.");
            return null;
        }

        // The configured model first, then the fallbacks when it is overloaded, rate limited or too slow.
        LinkedHashSet<String> models = new LinkedHashSet<>();
        models.add(model);
        models.addAll(fallbackModels);

        long startTime = System.currentTimeMillis();
        for (String candidate : models) {
            long remaining = TOTAL_BUDGET_MS - (System.currentTimeMillis() - startTime);
            if (remaining < MIN_ATTEMPT_MS) {
                log.warn("Gemini time budget used up before trying model={}", candidate);
                break;
            }
            Attempt attempt = callModel(candidate, systemInstruction, contents, apiKey, (int) Math.min(PER_MODEL_READ_TIMEOUT_MS, remaining), startTime);
            if (attempt.response() != null) {
                if (!candidate.equals(model)) {
                    log.info("Gemini model={} unavailable; answered with fallback model={}", model, candidate);
                }
                return attempt.response();
            }
            if (!attempt.tryNextModel()) {
                break;
            }
        }
        return null;
    }

    private record Attempt(GeminiResponse response, boolean tryNextModel) {}

    private Attempt callModel(
            String model,
            String systemInstruction,
            List<Map<String, Object>> contents,
            String apiKey,
            int readTimeoutMs,
            long startTime
    ) {
        try {
            String url = "https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("x-goog-api-key", apiKey);

            Map<String, Object> requestBody = new HashMap<>();

            // 1. Official Google Gemini systemInstruction
            if (systemInstruction != null && !systemInstruction.isBlank()) {
                requestBody.put("systemInstruction", Map.of(
                        "parts", List.of(Map.of("text", systemInstruction))
                ));
            }

            // 2. Multi-turn conversation contents
            requestBody.put("contents", contents);

            // 3. Generation config. Gemini 3 thinks at length by default, which makes even "Xin chào"
            // slow; a chat reply needs only light reasoning.
            Map<String, Object> generationConfig = new HashMap<>();
            generationConfig.put("temperature", 0.4);
            generationConfig.put("maxOutputTokens", 4096);
            if (model.toLowerCase(Locale.ROOT).startsWith("gemini-3")) {
                generationConfig.put("thinkingConfig", Map.of("thinkingLevel", "low"));
            }
            requestBody.put("generationConfig", generationConfig);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            RestTemplate client = readTimeoutMs >= PER_MODEL_READ_TIMEOUT_MS ? restTemplate : buildRestTemplate(readTimeoutMs);
            ResponseEntity<String> response = client.exchange(url, HttpMethod.POST, entity, String.class);

            long latencyMs = System.currentTimeMillis() - startTime;

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode candidates = root.path("candidates");
                if (candidates.isArray() && !candidates.isEmpty()) {
                    JsonNode first = candidates.get(0);
                    JsonNode parts = first.path("content").path("parts");
                    if (parts.isArray() && !parts.isEmpty()) {
                        String reply = "";
                        for (JsonNode part : parts) {
                            if (!part.path("thought").asBoolean(false) && !part.path("text").asText("").isBlank()) {
                                reply = part.path("text").asText();
                                break;
                            }
                        }
                        if (reply.isBlank()) {
                            reply = parts.get(0).path("text").asText();
                        }
                        int promptTokens = root.path("usageMetadata").path("promptTokenCount").asInt(100);
                        int candidatesTokens = root.path("usageMetadata").path("candidatesTokenCount").asInt(150);

                        return new Attempt(new GeminiResponse(reply, promptTokens, candidatesTokens, latencyMs, true), false);
                    }
                }
            }
            return new Attempt(null, false);
        } catch (HttpStatusCodeException e) {
            int status = e.getStatusCode().value();
            String reason = status == 401 || status == 403 ? "unauthorized"
                    : status == 429 ? "rate_limit"
                    : status >= 500 ? "service_unavailable"
                    : "client_error";
            String body = e.getResponseBodyAsString();
            String snippet = body != null && body.length() > 200 ? body.substring(0, 200) + "..." : body;
            log.warn("Gemini API rejected model={} reason={} status={} body={}",
                    model, reason, status, snippet);
            // 404: model retired or unknown; 429: rate limited; 5xx: overloaded ("high demand").
            return new Attempt(null, status == 404 || status == 429 || status >= 500);
        } catch (ResourceAccessException e) {
            log.warn("Gemini model={} timeout/network error after {} ms: {}", model, readTimeoutMs, e.getMessage());
            return new Attempt(null, true);
        } catch (Exception e) {
            log.error("Failed to invoke Google Gemini Multi-Turn API with model={}: {}", model, e.getMessage());
            return new Attempt(null, false);
        }
    }
}
