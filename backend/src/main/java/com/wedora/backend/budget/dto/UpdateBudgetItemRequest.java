package com.wedora.backend.budget.dto;

import com.wedora.backend.budget.entity.PaymentStatus;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdateBudgetItemRequest(
        @NotBlank(message = "Danh mục không được để trống nhé")
        @Size(max = 50, message = "Danh mục không được vượt quá 50 ký tự nhé")
        String category,

        @NotBlank(message = "Tên khoản chi không được để trống nhé")
        @Size(max = 150, message = "Tên khoản chi không được vượt quá 150 ký tự nhé")
        String itemName,

        @NotNull(message = "Chi phí dự kiến không được để trống nhé")
        @DecimalMin(value = "0.00", message = "Chi phí dự kiến không được nhỏ hơn 0 nhé")
        @Digits(integer = 13, fraction = 2, message = "Chi phí dự kiến không hợp lệ")
        BigDecimal estimatedCost,

        @DecimalMin(value = "0.00", message = "Chi phí thực tế không được nhỏ hơn 0 nhé")
        @Digits(integer = 13, fraction = 2, message = "Chi phí thực tế không hợp lệ")
        BigDecimal actualCost,

        @NotNull(message = "Trạng thái thanh toán không được để trống nhé")
        PaymentStatus paymentStatus,

        LocalDate paidAt,

        @NotNull(message = "Phiên bản dữ liệu không được để trống")
        Long version
) {
    @AssertTrue(message = "Khoản đã thanh toán phải có chi phí thực tế và ngày thanh toán; các trạng thái khác không được có ngày thanh toán")
    public boolean isPaymentInformationConsistent() {
        if (paymentStatus == null)
            return true;

        if (paymentStatus == PaymentStatus.PAID)
            return actualCost != null && paidAt != null;

        return paidAt == null;
    }
}