package com.wedora.backend.checklist.repository;

import com.wedora.backend.checklist.entity.Task;
import com.wedora.backend.checklist.entity.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TaskRepository extends JpaRepository<Task, Long>, JpaSpecificationExecutor<Task> {
    long countByWeddingId(Long weddingId);

    long countByWeddingIdAndStatus(Long weddingId, TaskStatus status);
}