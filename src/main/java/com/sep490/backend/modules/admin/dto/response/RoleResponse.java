package com.sep490.backend.modules.admin.dto.response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

/**
 * Thông tin vai trò.
 */
@Getter
@Setter
@Builder
public class RoleResponse {
    private Integer id;
    private String name;
    private String description;
    private Set<String> permissions;
}
