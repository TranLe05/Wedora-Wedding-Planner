package com.wedora.backend.assistant.entity;

import com.wedora.backend.shared.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "chat_messages")
public class ChatMessage extends BaseEntity {
    @Column(name = "conversation_id", nullable = false)
    private Long conversationId;

    @Column(nullable = false, length = 20)
    private String role;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "tokens_used")
    private Integer tokensUsed = 0;

    public ChatMessage(Long conversationId, String role, String content, Integer tokensUsed) {
        this.conversationId = conversationId;
        this.role = role;
        this.content = content;
        this.tokensUsed = tokensUsed;
    }
}