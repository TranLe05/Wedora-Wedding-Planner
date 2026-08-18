package com.wedora.backend.checklist.entity;

import com.wedora.backend.shared.entity.BaseEntity;
import com.wedora.backend.wedding.entity.Wedding;
import com.wedora.backend.membership.entity.WeddingMember;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(
        name = "tasks",
        indexes = {
                @Index(name = "idx_tasks_wedding_status", columnList = "wedding_id, status"),
                @Index(name = "idx_tasks_wedding_deadline", columnList = "wedding_id, deadline"),
                @Index(name = "idx_tasks_assigned_member", columnList = "assigned_member_id")
        }
)
public class Task extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "wedding_id",
            nullable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_tasks_wedding")
    )
    private Wedding wedding;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 50)
    private String category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TaskPriority priority = TaskPriority.MEDIUM;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "assigned_member_id",
            foreignKey = @ForeignKey(name = "fk_tasks_assigned_member")
    )
    private WeddingMember assignedMember;

    @Column
    private LocalDate deadline;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TaskStatus status = TaskStatus.TODO;

    @Column(columnDefinition = "TEXT")
    private String note;

    @Version
    @Column(nullable = false)
    private Long version;
}
