package com.wedora.backend.wedding.dto;

import com.wedora.backend.membership.entity.MemberRole;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record WeddingResponse(
        Long id,
        String weddingName,
        LocalDate weddingDate,
        LocalTime weddingTime,
        String location,
        String style,
        BigDecimal totalBudget,
        Integer guestCountEst,
        String coupleAvatarUrl,
        Long createdById,
        String createdByName,
        MemberRole myRole,
        Long version,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

}