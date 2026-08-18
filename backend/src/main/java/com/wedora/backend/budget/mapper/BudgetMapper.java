package com.wedora.backend.budget.mapper;

import com.wedora.backend.budget.dto.BudgetItemResponse;
import com.wedora.backend.budget.entity.BudgetItem;
import org.springframework.stereotype.Component;

@Component
public class BudgetMapper {
    public BudgetItemResponse toResponse(BudgetItem item) {
        return new BudgetItemResponse(
                item.getId(),
                item.getWedding().getId(),
                item.getCategory(),
                item.getItemName(),
                item.getEstimatedCost(),
                item.getActualCost(),
                item.getPaymentStatus(),
                item.getPaidAt(),
                item.getVersion(),
                item.getCreatedAt(),
                item.getUpdatedAt()
        );
    }
}