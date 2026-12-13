package com.sep490.backend.modules.ai.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SpeechRequest(@NotBlank @Size(max = 1500) String text) {}
