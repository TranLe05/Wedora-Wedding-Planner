package com.wedora.backend.membership.entity;

import com.wedora.backend.shared.entity.BaseEntity;
import com.wedora.backend.wedding.entity.Wedding;
import com.wedora.backend.user.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(
        name = "member_invitations",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_member_invitations_token_hash", columnNames = "token_hash")
        },
        indexes = {
                @Index(name = "idx_member_invitations_wedding_status", columnList = "wedding_id, status"),
                @Index(name = "idx_member_invitations_email", columnList = "invitee_email")
        }
)
public class MemberInvitation extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "wedding_id",
            nullable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_member_invitations_wedding")
    )
    private Wedding wedding;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "invited_by",
            nullable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_member_invitations_invited_by")
    )
    private User invitedBy;

    @Column(name = "invitee_email", nullable = false, length = 255)
    private String inviteeEmail;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MemberRole role;

    @Column(name = "token_hash", nullable = false, length = 64)
    private String tokenHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InvitationStatus status = InvitationStatus.PENDING;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;
}
