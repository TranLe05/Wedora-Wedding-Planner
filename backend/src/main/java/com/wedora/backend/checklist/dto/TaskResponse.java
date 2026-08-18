package com.wedora.backend.checklist.dto;

import com.wedora.backend.checklist.entity.TaskPriority;
import com.wedora.backend.checklist.entity.TaskStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record TaskResponse(
        Long id,
        Long weddingId,
        String title,
        String category,
        TaskPriority priority,
        Long assignedMemberId,
        Long assignedUserId,
        String assignedMemberName,
        LocalDate deadline,
        TaskStatus status,
        String note,
        Long version,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}