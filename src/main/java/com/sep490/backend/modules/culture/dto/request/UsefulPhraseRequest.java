package com.sep490.backend.modules.culture.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Cụm từ hữu ích trong bài.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsefulPhraseRequest {
    private String word;
    private String pronunciation;
    private String meaning;
    private String context;
    private String audioUrl;
}
