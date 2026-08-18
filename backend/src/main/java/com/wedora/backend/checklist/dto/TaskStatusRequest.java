package com.wedora.backend.checklist.dto;

import com.wedora.backend.checklist.entity.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record TaskStatusRequest(
        @NotNull
        TaskStatus status,

        @NotNull(message = "Phiên bản dữ liệu không được để trống")
        Long version
) {
}