package com.sep490.backend.modules.ai.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.common.exception.AppException;
import com.sep490.backend.common.exception.ErrorCode;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Clock;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** Calls the local Piper service (deployment/speech). It is optional: when it is down, learners get a 503. */
@Slf4j
@Service
public class SpeechService {
    static final int REQUESTS_PER_MINUTE = 30;
    private static final int CONCURRENT_REQUESTS = 4;

    private record Window(long minute, int count) {}

    private final ObjectMapper json;
    private final Clock clock;
    private final URI endpoint;
    private final HttpClient http = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1).connectTimeout(Duration.ofSeconds(2)).build();
    private final Semaphore slots = new Semaphore(CONCURRENT_REQUESTS);
    private final Map<String, Window> usage = new ConcurrentHashMap<>();

    public SpeechService(ObjectMapper json, Clock clock, @Value("${app.speech.url:}") String url) {
        this.json = json;
        this.clock = clock;
        this.endpoint = url.isBlank() ? null : URI.create(url.replaceAll("/+$", "") + "/speak");
    }

    public byte[] speak(String user, String text) {
        if (endpoint == null) throw new AppException(ErrorCode.SPEECH_UNAVAILABLE);
        countRequest(user);
        if (!slots.tryAcquire()) throw new AppException(ErrorCode.SPEECH_UNAVAILABLE);
        try {
            var request = HttpRequest.newBuilder(endpoint).timeout(Duration.ofSeconds(20))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofByteArray(json.writeValueAsBytes(Map.of("text", text))))
                    .build();
            var response = http.send(request, HttpResponse.BodyHandlers.ofByteArray());
            if (response.statusCode() == 200 && response.body().length > 0) return response.body();
            log.warn("Speech service answered with status {}", response.statusCode());
        } catch (IOException unavailable) {
            log.warn("Speech service is unavailable: {}", unavailable.getClass().getSimpleName());
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } finally {
            slots.release();
        }
        throw new AppException(ErrorCode.SPEECH_UNAVAILABLE);
    }

    private void countRequest(String user) {
        long minute = clock.millis() / 60_000;
        usage.values().removeIf(window -> window.minute() != minute);
        var window = usage.merge(user, new Window(minute, 1),
                (old, first) -> old.minute() == minute ? new Window(minute, old.count() + 1) : first);
        if (window.count() > REQUESTS_PER_MINUTE) throw new AppException(ErrorCode.SPEECH_RATE_LIMIT_EXCEEDED);
    }
}
