package com.sep490.backend.modules.admin.dto.response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Một quy tắc XP.
 */
@Getter
@Setter
@Builder
public class XpRuleResponse {
    private Long id;
    private String eventType;
    private String eventName;
    private Integer xpReward;
    private Integer dailyCap;
    private Boolean active;
    private LocalDateTime createdAt;
}
