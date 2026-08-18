package com.wedora.backend.budget.service;

import com.wedora.backend.budget.dto.*;
import com.wedora.backend.budget.entity.BudgetItem;
import com.wedora.backend.budget.entity.PaymentStatus;
import com.wedora.backend.budget.mapper.BudgetMapper;
import com.wedora.backend.budget.repository.BudgetItemRepository;
import com.wedora.backend.shared.exception.ResourceNotFoundException;
import com.wedora.backend.wedding.entity.Wedding;
import com.wedora.backend.wedding.repository.WeddingRepository;
import com.wedora.backend.wedding.service.WeddingAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BudgetService {
    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");
    private final BudgetItemRepository budgetItemRepository;
    private final WeddingRepository weddingRepository;
    private final WeddingAccessService weddingAccessService;
    private final BudgetMapper budgetMapper;

    public BudgetOverviewResponse getOverview(Long weddingId, Long userId, String category, PaymentStatus paymentStatus, String query) {
        weddingAccessService.requireMember(weddingId, userId);
        Wedding wedding = weddingAccessService.getWeddingEntityById(weddingId);
        List<BudgetItem> items = findItems(weddingId, category, paymentStatus, query);

        return new BudgetOverviewResponse(
                summarize(wedding.getVersion(), wedding.getTotalBudget(), items),
                items.stream().map(budgetMapper::toResponse).toList()
        );
    }

    public BudgetItemResponse getItem(Long weddingId, Long itemId, Long userId) {
        weddingAccessService.requireMember(weddingId, userId);
        return budgetMapper.toResponse(requireActiveItem(weddingId, itemId));
    }

    @Transactional
    public BudgetSummaryResponse updateTotalBudget(Long weddingId, Long userId, UpdateTotalBudgetRequest request) {
        weddingAccessService.requireEditor(weddingId, userId);
        Wedding wedding = weddingAccessService.getWeddingEntityById(weddingId);
        requireCurrentWeddingVersion(wedding, request.version());
        wedding.setTotalBudget(request.totalBudget());
        weddingRepository.saveAndFlush(wedding);

        return summarize(wedding.getVersion(), wedding.getTotalBudget(), findItems(weddingId, null, null, null));
    }

    @Transactional
    public BudgetItemResponse createItem(Long weddingId, Long userId, CreateBudgetItemRequest request) {
        weddingAccessService.requireEditor(weddingId, userId);
        Wedding wedding = weddingAccessService.getWeddingEntityById(weddingId);
        BudgetItem item = new BudgetItem();
        item.setWedding(wedding);
        apply(item, request.category(), request.itemName(), request.estimatedCost(), request.actualCost(), request.paymentStatus(), request.paidAt());

        return budgetMapper.toResponse(budgetItemRepository.saveAndFlush(item));
    }

    @Transactional
    public BudgetItemResponse updateItem(Long weddingId, Long itemId, Long userId, UpdateBudgetItemRequest request) {
        weddingAccessService.requireEditor(weddingId, userId);
        BudgetItem item = requireActiveItem(weddingId, itemId);
        requireCurrentVersion(item, request.version());
        apply(item, request.category(), request.itemName(), request.estimatedCost(), request.actualCost(), request.paymentStatus(), request.paidAt());

        return budgetMapper.toResponse(budgetItemRepository.saveAndFlush(item));
    }

    @Transactional
    public BudgetItemResponse updatePaymentStatus(Long weddingId, Long itemId, Long userId, BudgetPaymentStatusRequest request) {
        weddingAccessService.requireEditor(weddingId, userId);
        BudgetItem item = requireActiveItem(weddingId, itemId);
        requireCurrentVersion(item, request.version());

        if (request.paymentStatus() == PaymentStatus.PAID && item.getActualCost() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Hãy nhập chi phí thực tế trước khi đánh dấu đã thanh toán");
        }

        item.setPaymentStatus(request.paymentStatus());
        item.setPaidAt(request.paidAt());

        return budgetMapper.toResponse(budgetItemRepository.saveAndFlush(item));
    }

    @Transactional
    public void deleteItem(Long weddingId, Long itemId, Long userId, Long version) {
        weddingAccessService.requireEditor(weddingId, userId);
        BudgetItem item = requireActiveItem(weddingId, itemId);
        requireCurrentVersion(item, version);
        item.setDeletedAt(LocalDateTime.now());
        budgetItemRepository.saveAndFlush(item);
    }

    private List<BudgetItem> findItems(Long weddingId, String category, PaymentStatus paymentStatus, String query) {
        Specification<BudgetItem> specification = (root, criteriaQuery, builder) -> builder.and(
                builder.equal(root.get("wedding").get("id"), weddingId),
                builder.isNull(root.get("deletedAt"))
        );

        if (category != null && !category.isBlank()) {
            String normalizedCategory = normalize(category).toLowerCase();
            specification = specification.and((root, criteriaQuery, builder) ->
                    builder.equal(builder.lower(root.get("category")), normalizedCategory));
        }

        if (paymentStatus != null) {
            specification = specification.and((root, criteriaQuery, builder) ->
                    builder.equal(root.get("paymentStatus"), paymentStatus));
        }

        if (query != null && !query.isBlank()) {
            String pattern = "%" + normalize(query).toLowerCase() + "%";
            specification = specification.and((root, criteriaQuery, builder) -> builder.or(
                    builder.like(builder.lower(root.get("itemName")), pattern),
                    builder.like(builder.lower(root.get("category")), pattern)
            ));
        }

        return budgetItemRepository.findAll(
                specification,
                Sort.by(Sort.Order.asc("category"), Sort.Order.asc("itemName"), Sort.Order.desc("createdAt"))
        );
    }

    private BudgetSummaryResponse summarize(Long weddingVersion, BigDecimal totalBudget, List<BudgetItem> items) {
        BigDecimal safeBudget = money(totalBudget);
        BigDecimal estimated = items.stream()
                .map(BudgetItem::getEstimatedCost)
                .map(this::money)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal actual = items.stream()
                .map(BudgetItem::getActualCost)
                .map(this::money)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal usagePercent = safeBudget.signum() == 0
                ? BigDecimal.ZERO.setScale(2)
                : actual.multiply(ONE_HUNDRED).divide(safeBudget, 2, RoundingMode.HALF_UP);

        return new BudgetSummaryResponse(
                safeBudget,
                estimated,
                actual,
                safeBudget.subtract(estimated),
                safeBudget.subtract(actual),
                usagePercent,
                estimated.compareTo(safeBudget) > 0,
                actual.compareTo(safeBudget) > 0,
                items.size(),
                weddingVersion
        );
    }

    private BudgetItem requireActiveItem(Long weddingId, Long itemId) {
        return budgetItemRepository.findById(itemId)
                .filter(item -> item.getWedding().getId().equals(weddingId))
                .filter(item -> item.getDeletedAt() == null)
                .orElseThrow(() -> new ResourceNotFoundException("Khoản chi", itemId));
    }

    private void requireCurrentVersion(BudgetItem item, Long requestedVersion) {
        if (requestedVersion == null || !requestedVersion.equals(item.getVersion())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Khoản chi vừa được thành viên khác cập nhật. Vui lòng tải lại dữ liệu"
            );
        }
    }

    private void requireCurrentWeddingVersion(Wedding wedding, Long requestedVersion) {
        if (requestedVersion == null || !requestedVersion.equals(wedding.getVersion())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Kế hoạch cưới vừa được thành viên khác cập nhật. Vui lòng tải lại dữ liệu"
            );
        }
    }

    private void apply(
            BudgetItem item,
            String category,
            String itemName,
            BigDecimal estimatedCost,
            BigDecimal actualCost,
            PaymentStatus paymentStatus,
            java.time.LocalDate paidAt
    ) {
        item.setCategory(normalize(category));
        item.setItemName(normalize(itemName));
        item.setEstimatedCost(estimatedCost);
        item.setActualCost(actualCost);
        item.setPaymentStatus(paymentStatus);
        item.setPaidAt(paidAt);
    }

    private BigDecimal money(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private String normalize(String value) {
        return value.trim().replaceAll("\\s+", " ");
    }
}