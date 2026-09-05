package com.wedora.backend.assistant.repository;

import com.wedora.backend.assistant.entity.ConversationSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ConversationSummaryRepository extends JpaRepository<ConversationSummary, Long> {
    Optional<ConversationSummary> findByConversationId(Long conversationId);
}