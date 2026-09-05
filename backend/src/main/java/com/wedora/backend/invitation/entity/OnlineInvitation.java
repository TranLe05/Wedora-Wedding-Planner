package com.wedora.backend.invitation.entity;

import com.wedora.backend.shared.entity.BaseEntity;
import com.wedora.backend.wedding.entity.Wedding;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(
        name = "online_invitations",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_online_invitations_wedding", columnNames = "wedding_id"),
                @UniqueConstraint(name = "uk_online_invitations_public_slug", columnNames = "public_slug")
        },
        indexes = {
                @Index(name = "idx_online_invitations_status", columnList = "status")
        }
)
public class OnlineInvitation extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "wedding_id",
            nullable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_online_invitations_wedding")
    )
    private Wedding wedding;

    @Column(name = "template_key", nullable = false, length = 50)
    private String templateKey;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(name = "date")
    private LocalDate date;

    @Column(name = "time")
    private LocalTime time;

    @Column(name = "location", length = 255)
    private String location;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    @Column(name = "cover_image_url", columnDefinition = "TEXT")
    private String coverImageUrl;

    @Column(name = "cover_image_public_id", length = 255)
    private String coverImagePublicId;

    @Column(name = "public_slug", nullable = false, length = 100)
    private String publicSlug;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OnlineInvitationStatus status = OnlineInvitationStatus.DRAFT;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @Column(name = "custom_data", columnDefinition = "TEXT")
    private String customData;

    @Version
    @Column(nullable = false)
    private Long version;
}
