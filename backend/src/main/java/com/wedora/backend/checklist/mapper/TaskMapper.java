package com.wedora.backend.checklist.mapper;

import com.wedora.backend.checklist.dto.TaskResponse;
import com.wedora.backend.checklist.entity.Task;
import com.wedora.backend.membership.entity.WeddingMember;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {
    public TaskResponse toResponse(Task task) {
        WeddingMember assignedMember = task.getAssignedMember();

        return new TaskResponse(
                task.getId(),
                task.getWedding().getId(),
                task.getTitle(),
                task.getCategory(),
                task.getPriority(),
                assignedMember == null ? null : assignedMember.getId(),
                assignedMember == null ? null : assignedMember.getUser().getId(),
                assignedMember == null ? null : assignedMember.getUser().getFullName(),
                task.getDeadline(),
                task.getStatus(),
                task.getNote(),
                task.getVersion(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}