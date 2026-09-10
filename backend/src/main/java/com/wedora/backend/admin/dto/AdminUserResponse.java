package com.wedora.backend.admin.dto;

import com.wedora.backend.user.entity.SystemRole;
import com.wedora.backend.user.entity.UserStatus;

import java.time.LocalDateTime;

public record AdminUserResponse(
        Long id,
        String fullName,
        String email,
        String avatarUrl,
        SystemRole systemRole,
        UserStatus status,
        LocalDateTime createdAt
) {

}