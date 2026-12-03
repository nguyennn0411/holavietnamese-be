package com.sep490.backend.modules.explore.dto.response;

import java.util.List;

public record LearningContentLinksResponse(
        List<Long> lessonIds, List<Long> vocabularyIds, List<String> cultureArticleIds) {}
