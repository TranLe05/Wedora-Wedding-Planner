package com.wedora.backend.guest.entity;

import com.wedora.backend.shared.entity.BaseEntity;
import com.wedora.backend.wedding.entity.Wedding;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(
        name = "guests",
        indexes = {
                @Index(name = "idx_guests_wedding", columnList = "wedding_id"),
                @Index(name = "idx_guests_group", columnList = "group_id"),
                @Index(name = "idx_guests_wedding_side", columnList = "wedding_id, side")
        }
)
public class Guest extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "wedding_id",
            nullable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_guests_wedding")
    )
    private Wedding wedding;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id", foreignKey = @ForeignKey(name = "fk_guests_group"))
    private GuestGroup group;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id", foreignKey = @ForeignKey(name = "fk_guests_table"))
    private WeddingTable table;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(length = 20)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private GuestSide side = GuestSide.COMMON;

    @Column(columnDefinition = "TEXT")
    private String note;

    @Column(name = "is_invitation_sent", nullable = false)
    private boolean isInvitationSent = false;

    @Version
    @Column(nullable = false)
    private Long version;
}
