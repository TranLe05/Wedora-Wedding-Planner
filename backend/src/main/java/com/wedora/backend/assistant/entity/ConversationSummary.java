package com.wedora.backend.assistant.entity;

import com.wedora.backend.shared.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "conversation_summaries")
public class ConversationSummary extends BaseEntity {
    @Column(name = "conversation_id", nullable = false, unique = true)
    private Long conversationId;

    @Column(name = "summary_text", columnDefinition = "TEXT")
    private String summaryText;

    @Column(name = "summarized_up_to_message_id")
    private Long summarizedUpToMessageId;
}