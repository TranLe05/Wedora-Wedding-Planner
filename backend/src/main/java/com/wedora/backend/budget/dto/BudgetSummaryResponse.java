package com.wedora.backend.budget.dto;

import java.math.BigDecimal;

public record BudgetSummaryResponse(
        BigDecimal totalBudget,
        BigDecimal totalEstimatedCost,
        BigDecimal totalActualCost,
        BigDecimal projectedRemainingBudget,
        BigDecimal remainingBudget,
        BigDecimal actualUsagePercent,
        boolean overEstimatedBudget,
        boolean overActualBudget,
        long itemCount,
        Long weddingVersion
) {

}