package com.wedora.backend.membership.entity;

import com.wedora.backend.shared.entity.BaseEntity;
import com.wedora.backend.wedding.entity.Wedding;
import com.wedora.backend.user.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(
        name = "wedding_members",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_wedding_members_wedding_user", columnNames = {"wedding_id", "user_id"})
        },
        indexes = {
                @Index(name = "idx_wedding_members_user", columnList = "user_id"),
                @Index(name = "idx_wedding_members_wedding_role", columnList = "wedding_id, role")
        }
)
public class WeddingMember extends BaseEntity {
        @ManyToOne(fetch = FetchType.LAZY, optional = false)
        @JoinColumn(
                name = "wedding_id",
                nullable = false,
                updatable = false,
                foreignKey = @ForeignKey(name = "fk_wedding_members_wedding")
        )
        private Wedding wedding;

        @ManyToOne(fetch = FetchType.LAZY, optional = false)
        @JoinColumn(
                name = "user_id",
                nullable = false,
                updatable = false,
                foreignKey = @ForeignKey(name = "fk_wedding_members_user")
        )
        private User user;

        @Enumerated(EnumType.STRING)
        @Column(nullable = false, length = 20)
        private MemberRole role;

        @CreationTimestamp
        @Column(name = "joined_at", nullable = false, updatable = false)
        private LocalDateTime joinedAt;
}
