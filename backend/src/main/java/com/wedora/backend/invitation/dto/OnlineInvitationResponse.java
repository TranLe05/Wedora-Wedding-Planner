package com.wedora.backend.invitation.dto;

import com.wedora.backend.invitation.entity.OnlineInvitationStatus;
import java.time.LocalDate;
import java.time.LocalTime;

public record OnlineInvitationResponse(
        Long id,
        String title,
        String message,
        LocalDate displayDate,
        LocalTime displayTime,
        String displayLocation,
        String templateKey,
        String customData,
        String coverImageUrl,
        String publicSlug,
        OnlineInvitationStatus status,
        Long version
) {}