package com.wedora.backend.checklist.controller;

import com.wedora.backend.auth.security.CustomUserPrincipal;
import com.wedora.backend.checklist.dto.*;
import com.wedora.backend.checklist.entity.TaskStatus;
import com.wedora.backend.checklist.service.ChecklistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/weddings/{weddingId}/tasks")
@RequiredArgsConstructor
public class ChecklistController {
    private final ChecklistService service;

    @GetMapping
    public List<TaskResponse> list(
            @PathVariable Long weddingId,
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @RequestParam(required=false) TaskStatus status,
            @RequestParam(required=false) Long assignedMemberId,
            @RequestParam(required=false) String category,
            @RequestParam(required=false) LocalDate dueBefore,
            @RequestParam(required=false) String query
    ){
        return service.list(weddingId, principal.getUserId(), status, assignedMemberId, category, dueBefore, query);
    }

    @GetMapping("/summary")
    public ChecklistSummaryResponse summary(
            @PathVariable Long weddingId,
            @AuthenticationPrincipal CustomUserPrincipal principal
    ){
        return service.summary(weddingId, principal.getUserId());
    }

    @GetMapping("/{taskId}")
    public TaskResponse get(
            @PathVariable Long weddingId,
            @PathVariable Long taskId,
            @AuthenticationPrincipal CustomUserPrincipal principal
    ){
        return service.get(weddingId, taskId, principal.getUserId());
    }

    @PostMapping
    public ResponseEntity<TaskResponse> create(
            @PathVariable Long weddingId,
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody TaskRequest request
    ){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(weddingId, principal.getUserId(), request));
    }

    @PutMapping("/{taskId}")
    public TaskResponse update(
            @PathVariable Long weddingId,
            @PathVariable Long taskId,
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody TaskRequest request
    ){
        return service.update(weddingId, taskId, principal.getUserId(), request);
    }

    @PatchMapping("/{taskId}/status")
    public TaskResponse status(
            @PathVariable Long weddingId,
            @PathVariable Long taskId,
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody TaskStatusRequest request
    ){
        return service.updateStatus(weddingId, taskId, principal.getUserId(), request);
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> delete(
            @PathVariable Long weddingId,
            @PathVariable Long taskId,
            @RequestParam Long version,
            @AuthenticationPrincipal CustomUserPrincipal principal
    ){
        service.delete(weddingId, taskId, principal.getUserId(), version);
        return ResponseEntity.noContent().build();
    }
}