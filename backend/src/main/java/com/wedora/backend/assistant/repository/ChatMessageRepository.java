package com.wedora.backend.assistant.repository;

import com.wedora.backend.assistant.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findTop8ByConversationIdAndIdGreaterThanOrderByIdAsc(Long conversationId, Long lastId);

    List<ChatMessage> findByConversationIdAndIdGreaterThanOrderByIdAsc(Long conversationId, Long lastId);

    List<ChatMessage> findTop20ByConversationIdOrderByCreatedAtDesc(Long conversationId);
}