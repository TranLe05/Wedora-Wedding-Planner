package com.wedora.backend.budget.dto;

import com.wedora.backend.budget.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record BudgetItemResponse(
        Long id,
        Long weddingId,
        String category,
        String itemName,
        BigDecimal estimatedCost,
        BigDecimal actualCost,
        PaymentStatus paymentStatus,
        LocalDate paidAt,
        Long version,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

}