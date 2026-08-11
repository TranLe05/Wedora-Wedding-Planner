package com.wedora.backend.membership.dto;

import com.wedora.backend.membership.entity.MemberRole;
import java.time.LocalDateTime;

public record MemberResponse(
        Long id,
        Long userId,
        String fullName,
        String email,
        String avatarUrl,
        MemberRole role,
        LocalDateTime joinedAt
) {
}