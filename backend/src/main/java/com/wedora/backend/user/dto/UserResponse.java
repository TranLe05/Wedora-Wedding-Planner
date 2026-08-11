package com.wedora.backend.user.dto;

import com.wedora.backend.user.entity.SystemRole;
import com.wedora.backend.user.entity.UserStatus;

import java.time.LocalDateTime;

public record UserResponse(
    Long id,
    String fullName,
    String email,
    String avatarUrl,
    SystemRole systemRole,
    UserStatus status,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}
