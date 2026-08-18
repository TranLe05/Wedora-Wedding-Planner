package com.wedora.backend.checklist.dto;

import com.wedora.backend.checklist.entity.TaskPriority;
import com.wedora.backend.checklist.entity.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TaskRequest(
        @NotBlank
        @Size(max = 200)
        String title,

        @NotBlank
        @Size(max = 50)
        String category,

        @NotNull
        TaskPriority priority,

        Long assignedMemberId,

        LocalDate deadline,

        @NotNull
        TaskStatus status,

        @Size(max = 5000)
        String note,

        Long version
) {
}