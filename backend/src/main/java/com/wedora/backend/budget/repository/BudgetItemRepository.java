package com.wedora.backend.budget.repository;

import com.wedora.backend.budget.entity.BudgetItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface BudgetItemRepository extends JpaRepository<BudgetItem, Long>, JpaSpecificationExecutor<BudgetItem> {
    @Query("""
            select coalesce(sum(item.estimatedCost), 0)
            from BudgetItem item
            where item.wedding.id = :weddingId and item.deletedAt is null
            """)
    BigDecimal sumEstimatedCostByWeddingId(@Param("weddingId") Long weddingId);

    @Query("""
            select coalesce(sum(item.actualCost), 0)
            from BudgetItem item
            where item.wedding.id = :weddingId and item.deletedAt is null
            """)
    BigDecimal sumActualCostByWeddingId(@Param("weddingId") Long weddingId);
}