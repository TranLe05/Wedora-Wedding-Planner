package com.wedora.backend.budget.controller;

import com.wedora.backend.auth.security.CustomUserPrincipal;
import com.wedora.backend.budget.dto.*;
import com.wedora.backend.budget.entity.PaymentStatus;
import com.wedora.backend.budget.service.BudgetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/weddings/{weddingId}/budget")
@RequiredArgsConstructor
public class BudgetController {
    private final BudgetService budgetService;

    @GetMapping
    public BudgetOverviewResponse getOverview(
            @PathVariable Long weddingId,
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) PaymentStatus paymentStatus,
            @RequestParam(required = false) String query
    ) {
        return budgetService.getOverview(weddingId, principal.getUserId(), category, paymentStatus, query);
    }

    @PatchMapping("/total")
    public BudgetSummaryResponse updateTotalBudget(
            @PathVariable Long weddingId,
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody UpdateTotalBudgetRequest request
    ) {
        return budgetService.updateTotalBudget(weddingId, principal.getUserId(), request);
    }

    @GetMapping("/items/{itemId}")
    public BudgetItemResponse getItem(
            @PathVariable Long weddingId,
            @PathVariable Long itemId,
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {
        return budgetService.getItem(weddingId, itemId, principal.getUserId());
    }

    @PostMapping("/items")
    public ResponseEntity<BudgetItemResponse> createItem(
            @PathVariable Long weddingId,
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody CreateBudgetItemRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(budgetService.createItem(weddingId, principal.getUserId(), request));
    }

    @PutMapping("/items/{itemId}")
    public BudgetItemResponse updateItem(
            @PathVariable Long weddingId,
            @PathVariable Long itemId,
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody UpdateBudgetItemRequest request
    ) {
        return budgetService.updateItem(weddingId, itemId, principal.getUserId(), request);
    }

    @PatchMapping("/items/{itemId}/payment-status")
    public BudgetItemResponse updatePaymentStatus(
            @PathVariable Long weddingId,
            @PathVariable Long itemId,
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody BudgetPaymentStatusRequest request
    ) {
        return budgetService.updatePaymentStatus(weddingId, itemId, principal.getUserId(), request);
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<Void> deleteItem(
            @PathVariable Long weddingId,
            @PathVariable Long itemId,
            @RequestParam Long version,
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {
        budgetService.deleteItem(weddingId, itemId, principal.getUserId(), version);
        return ResponseEntity.noContent().build();
    }
}
