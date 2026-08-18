package com.wedora.backend.checklist.service;

import com.wedora.backend.checklist.dto.*;
import com.wedora.backend.checklist.entity.*;
import com.wedora.backend.checklist.mapper.TaskMapper;
import com.wedora.backend.checklist.repository.TaskRepository;
import com.wedora.backend.membership.entity.WeddingMember;
import com.wedora.backend.membership.repository.WeddingMemberRepository;
import com.wedora.backend.shared.exception.ResourceNotFoundException;
import com.wedora.backend.wedding.entity.Wedding;
import com.wedora.backend.wedding.service.WeddingAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ChecklistService {
    private final TaskRepository taskRepository;
    private final WeddingMemberRepository memberRepository;
    private final WeddingAccessService weddingAccessService;
    private final TaskMapper taskMapper;

    public List<TaskResponse> list(Long weddingId, Long userId, TaskStatus status, Long assignedMemberId, String category, LocalDate dueBefore, String query) {
        weddingAccessService.requireMember(weddingId, userId);

        Specification<Task> spec = (root, cq, cb) -> cb.equal(root.get("wedding").get("id"), weddingId);

        if (status != null)
            spec = spec.and((r,c,b) -> b.equal(r.get("status"), status));

        if (assignedMemberId != null)
            spec = spec.and((r,c,b) -> b.equal(r.get("assignedMember").get("id"), assignedMemberId));

        if (category != null && !category.isBlank())
            spec = spec.and((r,c,b) -> b.equal(b.lower(r.<String>get("category")), category.trim().toLowerCase()));

        if (dueBefore != null)
            spec = spec.and((r,c,b) -> b.lessThanOrEqualTo(r.get("deadline"), dueBefore));

        if (query != null && !query.isBlank()) {
            String pattern = "%" + query.trim().toLowerCase() + "%";
            spec = spec.and((r, c, b) -> b.or(b.like(b.lower(r.<String>get("title")), pattern), b.like(b.lower(r.<String>get("note")), pattern)));
        }

        return taskRepository.findAll(spec, Sort.by(Sort.Order.asc("status"), Sort.Order.asc("deadline"), Sort.Order.desc("createdAt"))).stream().map(taskMapper::toResponse).toList();
    }

    public TaskResponse get(Long weddingId, Long taskId, Long userId) {
        weddingAccessService.requireMember(weddingId,userId);

        return taskMapper.toResponse(requireTask(weddingId, taskId));
    }

    public ChecklistSummaryResponse summary(Long weddingId, Long userId) {
        weddingAccessService.requireMember(weddingId, userId);
        long total = taskRepository.countByWeddingId(weddingId);
        long todo = count(weddingId, TaskStatus.TODO);
        long progress = count(weddingId, TaskStatus.IN_PROGRESS);
        long done = count(weddingId, TaskStatus.DONE);
        long canceled = count(weddingId, TaskStatus.CANCELED);
        long active = total-canceled;
        int percent = active <= 0 ? 0 : (int)Math.round(done * 100.0 / active);

        return new ChecklistSummaryResponse(total, todo, progress, done, canceled, percent);
    }

    @Transactional
    public TaskResponse create(Long weddingId, Long userId, TaskRequest request) {
        weddingAccessService.requireEditor(weddingId, userId);
        Wedding wedding = weddingAccessService.getWeddingEntityById(weddingId);
        Task task = new Task();
        task.setWedding(wedding);
        apply(task, request, weddingId);

        return taskMapper.toResponse(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse update(Long weddingId, Long taskId, Long userId, TaskRequest request) {
        weddingAccessService.requireEditor(weddingId, userId);
        Task task = requireTask(weddingId, taskId);
        requireCurrentVersion(task, request.version());
        apply(task, request, weddingId);

        return taskMapper.toResponse(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse updateStatus(Long weddingId, Long taskId, Long userId, TaskStatusRequest request) {
        weddingAccessService.requireEditor(weddingId, userId);
        Task task=requireTask(weddingId, taskId);
        requireCurrentVersion(task, request.version());
        task.setStatus(request.status());

        return taskMapper.toResponse(taskRepository.save(task));
    }

    @Transactional
    public void delete(Long weddingId, Long taskId, Long userId, Long version) {
        weddingAccessService.requireEditor(weddingId, userId);
        Task task = requireTask(weddingId, taskId);
        requireCurrentVersion(task, version);
        taskRepository.delete(task);
    }

    private void apply(Task task, TaskRequest request, Long weddingId) {
        task.setTitle(normalize(request.title()));
        task.setCategory(normalize(request.category()));
        task.setPriority(request.priority());
        task.setDeadline(request.deadline());
        task.setStatus(request.status());
        task.setNote(optional(request.note()));
        task.setAssignedMember(resolveMember(weddingId,request.assignedMemberId()));
    }

    private WeddingMember resolveMember(Long weddingId, Long id) {
        if(id == null)
            return null;

        return memberRepository.findById(id).filter(m -> m.getWedding().getId().equals(weddingId)).orElseThrow(() -> new ResourceNotFoundException("Thành viên được phân công", id));
    }

    private Task requireTask(Long weddingId,Long id) {
        return taskRepository.findById(id).filter(t -> t.getWedding().getId().equals(weddingId)).orElseThrow(() -> new ResourceNotFoundException("Công việc", id));

    }

    private void requireCurrentVersion(Task task, Long requestedVersion) {
        if (requestedVersion == null || !requestedVersion.equals(task.getVersion())) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT,
                    "Công việc vừa được thành viên khác cập nhật. Vui lòng tải lại dữ liệu"
            );
        }
    }

    private long count(Long weddingId,TaskStatus status) {
        return taskRepository.countByWeddingIdAndStatus(weddingId, status);
    }

    private String normalize(String s) {
        return s.trim().replaceAll("\\s+", " ");
    }

    private String optional(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}