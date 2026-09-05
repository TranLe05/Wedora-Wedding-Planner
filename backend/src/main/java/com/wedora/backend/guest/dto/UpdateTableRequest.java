package com.wedora.backend.guest.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateTableRequest(
        @NotBlank(message = "Tên bàn không được để trống nhé")
        String name,

        @NotNull(message = "Sức chứa bàn không được để trống nhé")
        @Min(value = 1, message = "Sức chứa bàn phải lớn hơn 0 nhé")
        Integer capacity,

        @NotNull
        Long version
) {}