package com.wedora.backend.wedding.entity;

import com.wedora.backend.shared.entity.BaseEntity;
import com.wedora.backend.user.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(
        name = "weddings",
        indexes = {
                @Index(name = "idx_weddings_created_by", columnList = "created_by"),
                @Index(name = "idx_weddings_wedding_date", columnList = "wedding_date")
        }
)
public class Wedding extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "created_by",
            nullable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_weddings_created_by")
    )
    private User createdBy;

    @Column(name = "wedding_date", nullable = false)
    private LocalDate weddingDate;

    @Column(name = "wedding_time")
    private LocalTime weddingTime;

    @Column(name = "wedding_name", length = 150, nullable = false)
    private String weddingName;

    @Column(length = 255)
    private String location;

    @Column(length = 100)
    private String style;

    @Column(name = "total_budget", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalBudget = BigDecimal.ZERO;

    @Column(name = "guest_count_est", nullable = false)
    private Integer guestCountEst = 0;

    @Column(name = "couple_avatar_url", columnDefinition = "TEXT")
    private String coupleAvatarUrl;

    @Column(name = "couple_avatar_public_id", length = 255)
    private String coupleAvatarPublicId;

    @Version
    @Column(nullable = false)
    private Long version;
}
