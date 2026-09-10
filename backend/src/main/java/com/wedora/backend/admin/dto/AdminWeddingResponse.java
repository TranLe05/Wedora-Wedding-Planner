package com.wedora.backend.admin.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record AdminWeddingResponse(
        Long id,
        String weddingName,
        LocalDate weddingDate,
        String ownerFullName,
        String ownerEmail,
        BigDecimal totalBudget,
        Integer guestCountEst,
        long memberCount,
        LocalDateTime createdAt
) {

}