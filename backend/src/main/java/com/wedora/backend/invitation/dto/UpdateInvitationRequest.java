package com.wedora.backend.invitation.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record UpdateInvitationRequest(
        String title,
        String message,
        LocalDate displayDate,
        LocalTime displayTime,
        String displayLocation,
        String templateKey,
        String customData,
        @NotNull Long version
) {

}