package com.wedora.backend.assistant.service;

import com.wedora.backend.budget.service.BudgetService;
import com.wedora.backend.checklist.service.ChecklistService;
import com.wedora.backend.guest.service.GuestManagementService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class AssistantTools {
    private final BudgetService budgetService;
    private final ChecklistService checklistService;
    private final GuestManagementService guestService;

    public List<Map<String, Object>> getToolDefinitions() {
        return List.of(
                Map.of("type", "function", "function", Map.of(
                        "name", "get_budget_summary",
                        "description", "Get the current wedding budget summary, total spent, and remaining amount for the active wedding.",
                        "parameters", Map.of("type", "object", "properties", Map.of(), "required", List.of())
                )),
                Map.of("type", "function", "function", Map.of(
                        "name", "get_checklist_progress",
                        "description", "Get the task completion progress and checklist status for the active wedding.",
                        "parameters", Map.of("type", "object", "properties", Map.of(), "required", List.of())
                ))
        );
    }

    public String executeTool(String functionName, Long weddingId, Long userId) {
        try {
            return switch (functionName) {
                case "get_budget_summary" -> budgetService.getOverview(weddingId, userId, null, null, null).summary().toString();
                case "get_checklist_progress" -> checklistService.summary(weddingId, userId).toString();
                default -> "{\"error\": \"Function not found\"}";
            };
        } catch (Exception e) {
            return "{\"error\": \"Không thể lấy dữ liệu lúc này\"}";
        }
    }
}