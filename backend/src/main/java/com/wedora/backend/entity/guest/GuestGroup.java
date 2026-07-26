package com.wedora.backend.entity.guest;

import com.wedora.backend.entity.BaseEntity;
import com.wedora.backend.entity.Wedding;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(
        name = "guest_groups",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_guest_groups_wedding_name",
                        columnNames = {"wedding_id", "name"}
                )
        },
        indexes = {
                @Index(name = "idx_guest_groups_wedding", columnList = "wedding_id")
        }
)
public class GuestGroup extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "wedding_id",
            nullable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_guest_groups_wedding")
    )
    private Wedding wedding;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;
}
