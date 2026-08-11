package com.wedora.backend.membership.dto;

import com.wedora.backend.membership.entity.InvitationStatus;
import com.wedora.backend.membership.entity.MemberRole;
import java.time.LocalDateTime;

public record InvitationResponse(
        Long id,
        Long weddingId,
        String weddingName,
        String inviteeEmail,
        MemberRole role,
        InvitationStatus status,
        LocalDateTime expiresAt,
        LocalDateTime createdAt,
        String invitationToken
) {
}