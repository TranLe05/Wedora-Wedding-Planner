package com.wedora.backend.wedding.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record UpdateWeddingRequest(
        @NotBlank(message = "Hãy nhập tên cặp đôi hoặc tên kế hoạch cưới của bạn vào đây nhé")
        @Size(max = 150, message = "Tên không được vượt quá 150 ký tự")
        String weddingName,

        @NotNull(message = "Hãy chọn ngày cưới của bạn nhé")
        @FutureOrPresent(message = "Ngày cưới không được là ngày trong quá khứ")
        LocalDate weddingDate,

        LocalTime weddingTime,

        @NotBlank(message = "Hãy nhập địa điểm tổ chức của bạn vào đây nhé")
        @Size(max = 255, message = "Địa điểm không được vượt quá 255 ký tự")
        String location,

        @Size(max = 100, message = "Phong cách tổ chức không được vượt quá 100 ký tự")
        String style,

        @DecimalMin(value = "0.00", message = "Tổng ngân sách không được nhỏ hơn 0")
        @Digits(integer = 13, fraction = 2)
        BigDecimal totalBudget,

        @Min(value = 0, message = "Số lượng khách mời dự kiến không được nhỏ hơn 0")
        @Max(value = 100000, message = "Số lượng khách mời dự kiến không được vượt quá 100000")
        Integer guestCountEst,

        @NotNull(message = "Phiên bản dữ liệu không được để trống")
        Long version
) {
        @AssertTrue(message = "Giờ cưới không được nằm trong quá khứ")
        public boolean isValidWeddingDateTime() {
                if (weddingDate == null || weddingTime == null) {
                        return true;
                }

                LocalDateTime weddingDateTime = LocalDateTime.of(weddingDate, weddingTime);

                return weddingDateTime.isAfter(LocalDateTime.now());
        }
}
