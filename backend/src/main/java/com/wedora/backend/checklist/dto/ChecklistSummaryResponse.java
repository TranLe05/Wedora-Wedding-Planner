package com.wedora.backend.checklist.dto;

public record ChecklistSummaryResponse(
        long total,
        long todo,
        long inProgress,
        long done,
        long canceled,
        int progressPercent
) {
}