package com.wedora.backend.budget.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record UpdateTotalBudgetRequest(
        @NotNull(message = "Tổng ngân sách không được để trống nhé")
        @DecimalMin(value = "0.00", message = "Tổng ngân sách không được nhỏ hơn 0 nhé")
        @Digits(integer = 13, fraction = 2, message = "Tổng ngân sách không hợp lệ")
        BigDecimal totalBudget,

        @NotNull(message = "Phiên bản kế hoạch cưới không được để trống")
        Long version
) {

}