package com.wedora.backend.checklist.service;

import com.wedora.backend.checklist.dto.TaskRequest;
import com.wedora.backend.checklist.dto.TaskResponse;
import com.wedora.backend.checklist.entity.Task;
import com.wedora.backend.checklist.entity.TaskPriority;
import com.wedora.backend.checklist.entity.TaskStatus;
import com.wedora.backend.checklist.mapper.TaskMapper;
import com.wedora.backend.checklist.repository.TaskRepository;
import com.wedora.backend.membership.repository.WeddingMemberRepository;
import com.wedora.backend.shared.exception.ResourceNotFoundException;
import com.wedora.backend.wedding.entity.Wedding;
import com.wedora.backend.wedding.service.WeddingAccessService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChecklistServiceTest {
    @Mock TaskRepository taskRepository;
    @Mock WeddingMemberRepository memberRepository;
    @Mock WeddingAccessService weddingAccessService;
    @Mock TaskMapper taskMapper;
    @InjectMocks ChecklistService service;

    private final Long weddingId = 1L;
    private final Long userId = 10L;

    @BeforeEach
    void setup() {
        when(weddingAccessService.getWeddingEntityById(weddingId)).thenReturn(new Wedding());
    }

    @Test
    void createTask_withoutAssignee_savesTask() {
        TaskRequest request = new TaskRequest(
                "Đặt nhà hàng", "venue", TaskPriority.HIGH, null,
                LocalDate.of(2026, 10, 1), TaskStatus.TODO, "Gọi nhà hàng", null);
        TaskResponse expected = mock(TaskResponse.class);
        when(taskMapper.toResponse(any(Task.class))).thenReturn(expected);
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        TaskResponse result = service.create(weddingId, userId, request);

        assertSame(expected, result);
        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(taskRepository).save(captor.capture());
        Task saved = captor.getValue();
        assertEquals("Đặt nhà hàng", saved.getTitle());
        assertEquals(TaskPriority.HIGH, saved.getPriority());
        assertEquals(TaskStatus.TODO, saved.getStatus());
        assertNull(saved.getAssignedMember());
        verify(weddingAccessService).requireEditor(weddingId, userId);
    }

    @Test
    void createTask_withInvalidAssignee_throwsNotFound() {
        TaskRequest request = new TaskRequest(
                "Đặt nhà hàng", "venue", TaskPriority.MEDIUM, 99L,
                null, TaskStatus.TODO, null, null);
        when(memberRepository.findById(99L)).thenReturn(java.util.Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.create(weddingId, userId, request));
        verify(taskRepository, never()).save(any());
    }
}