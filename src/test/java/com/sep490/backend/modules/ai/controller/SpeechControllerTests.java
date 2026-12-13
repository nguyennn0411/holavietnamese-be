package com.sep490.backend.modules.ai.controller;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.sep490.backend.modules.ai.service.SpeechService;
import java.security.Principal;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class SpeechControllerTests {
    private final SpeechService speech = mock(SpeechService.class);
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new SpeechController(speech)).build();
    private final Principal learner = () -> "learner";

    @Test
    void returnsMp3() throws Exception {
        when(speech.speak("learner", "Chào bạn")).thenReturn(new byte[] {1, 2});
        mvc.perform(post("/api/ai/speech").principal(learner).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Chào bạn\"}"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("audio/mpeg"))
                .andExpect(content().bytes(new byte[] {1, 2}));
    }

    @Test
    void rejectsEmptyAndTooLongText() throws Exception {
        for (String text : new String[] {" ", "a".repeat(1501)})
            mvc.perform(post("/api/ai/speech").principal(learner).contentType(MediaType.APPLICATION_JSON)
                            .content("{\"text\":\"" + text + "\"}"))
                    .andExpect(status().isBadRequest());
        verifyNoInteractions(speech);
    }
}
