package com.wedora.backend.assistant.repository;

import com.wedora.backend.assistant.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {
    Optional<Conversation> findByWeddingIdAndUserId(Long weddingId, Long userId);
}