package com.wedora.backend.budget.dto;

import java.util.List;

public record BudgetOverviewResponse(
        BudgetSummaryResponse summary,
        List<BudgetItemResponse> items
) {

}