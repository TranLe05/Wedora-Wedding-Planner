package com.wedora.backend.assistant.entity;

import com.wedora.backend.shared.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "conversations")
public class Conversation extends BaseEntity {
    @Column(name = "wedding_id", nullable = false)
    private Long weddingId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    public Conversation(Long weddingId, Long userId) {
        this.weddingId = weddingId;
        this.userId = userId;
    }
}