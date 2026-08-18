package com.wedora.backend.budget.dto;

import com.wedora.backend.budget.entity.PaymentStatus;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record BudgetPaymentStatusRequest(
        @NotNull(message = "Trạng thái thanh toán không được để trống")
        PaymentStatus paymentStatus,

        LocalDate paidAt,

        @NotNull(message = "Phiên bản dữ liệu không được để trống")
        Long version
) {
    @AssertTrue(message = "Trạng thái PAID phải có ngày thanh toán; các trạng thái khác không được có ngày thanh toán")
    public boolean isPaidAtConsistent() {
        if (paymentStatus == null)
            return true;

        return paymentStatus == PaymentStatus.PAID ? paidAt != null : paidAt == null;
    }
}
