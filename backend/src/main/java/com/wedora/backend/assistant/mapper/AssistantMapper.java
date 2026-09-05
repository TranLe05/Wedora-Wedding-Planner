package com.wedora.backend.assistant.mapper;

import com.wedora.backend.assistant.dto.ChatMessageResponse;
import com.wedora.backend.assistant.entity.ChatMessage;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AssistantMapper {
    public ChatMessageResponse toResponse(ChatMessage message) {
        return new ChatMessageResponse(
                message.getId(),
                message.getRole(),
                message.getContent(),
                message.getCreatedAt()
        );
    }

    public List<ChatMessageResponse> toResponseList(List<ChatMessage> messages) {
        return messages.stream()
                .filter(m -> m.getRole().equals("user") || m.getRole().equals("assistant"))
                .map(this::toResponse)
                .toList();
    }
}