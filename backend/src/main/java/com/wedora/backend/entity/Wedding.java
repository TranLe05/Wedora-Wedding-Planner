package com.wedora.backend.entity;

import com.wedora.backend.entity.auth.User;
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

    @Column(name = "wedding_name", length = 150)
    private String weddingName;

    @Column(length = 255)
    private String location;

    @Column(length = 50)
    private String style;

    @Column(name = "total_budget", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalBudget = BigDecimal.ZERO;

    @Column(name = "guest_count_est", nullable = false)
    private Integer guestCountEst = 0;
}
