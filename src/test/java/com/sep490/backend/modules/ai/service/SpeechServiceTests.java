package com.sep490.backend.modules.ai.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sep490.backend.common.exception.AppException;
import com.sep490.backend.common.exception.ErrorCode;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SpeechServiceTests {
    private final ObjectMapper json = new ObjectMapper();
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-13T10:00:00Z"), ZoneOffset.UTC);
    private final AtomicReference<String> received = new AtomicReference<>();
    private volatile int status = 200;
    private HttpServer piper;

    @BeforeEach
    void startPiper() throws IOException {
        piper = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        piper.createContext("/speak", exchange -> {
            received.set(json.readTree(exchange.getRequestBody()).path("text").asText());
            byte[] audio = {1, 2, 3};
            exchange.sendResponseHeaders(status, audio.length);
            exchange.getResponseBody().write(audio);
            exchange.close();
        });
        piper.start();
    }

    @AfterEach
    void stopPiper() {
        piper.stop(0);
    }

    private SpeechService service() {
        return new SpeechService(json, clock, "http://127.0.0.1:" + piper.getAddress().getPort() + "/");
    }

    private static void assertCode(Runnable call, ErrorCode code) {
        assertThatThrownBy(call::run).isInstanceOfSatisfying(AppException.class,
                error -> assertThat(error.getErrorCode()).isEqualTo(code));
    }

    @Test
    void returnsAudioForVietnameseText() {
        assertThat(service().speak("a", "Chào bạn, rùa biển đẹp quá!")).containsExactly(1, 2, 3);
        assertThat(received.get()).isEqualTo("Chào bạn, rùa biển đẹp quá!");
    }

    @Test
    void reportsUnavailableWhenPiperFailsIsDownOrIsNotConfigured() {
        status = 503;
        var service = service();
        assertCode(() -> service.speak("a", "Chào"), ErrorCode.SPEECH_UNAVAILABLE);
        piper.stop(0);
        assertCode(() -> service.speak("a", "Chào"), ErrorCode.SPEECH_UNAVAILABLE);
        assertCode(() -> new SpeechService(json, clock, "").speak("a", "Chào"), ErrorCode.SPEECH_UNAVAILABLE);
    }

    @Test
    void limitsEachLearnerSeparately() {
        var service = service();
        for (int i = 0; i < SpeechService.REQUESTS_PER_MINUTE; i++) service.speak("a", "Chào");
        assertCode(() -> service.speak("a", "Chào"), ErrorCode.SPEECH_RATE_LIMIT_EXCEEDED);
        assertThat(service.speak("b", "Chào")).isNotEmpty();
    }
}
