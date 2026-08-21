package com.wedora.backend.wedding.dto;

import com.wedora.backend.membership.entity.MemberRole;

import java.math.BigDecimal;
import java.time.LocalDate;

public record WeddingDashboardResponse(
        Long weddingId,
        Long weddingVersion,
        String weddingName,
        LocalDate weddingDate,
        long daysUntilWedding,
        MemberRole myRole,
        long memberCount,
        long totalTasks,
        long completedTasks,
        int checklistProgressPercent,
        BigDecimal totalBudget,
        Integer guestCountEst,
        String coupleAvatarUrl
) {

}