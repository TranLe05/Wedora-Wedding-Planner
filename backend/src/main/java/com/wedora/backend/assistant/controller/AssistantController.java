package com.wedora.backend.assistant.controller;

import com.wedora.backend.assistant.dto.ChatRequest;
import com.wedora.backend.assistant.dto.ChatResponse;
import com.wedora.backend.assistant.dto.ChatMessageResponse;
import com.wedora.backend.assistant.service.AssistantOrchestrator;
import com.wedora.backend.auth.security.CustomUserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/weddings/{weddingId}/assistant")
@RequiredArgsConstructor
public class AssistantController {
    private final AssistantOrchestrator assistantOrchestrator;

    @PostMapping("/chat")
    public ChatResponse chat(
            @PathVariable Long weddingId,
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody ChatRequest request
    ) {
        String reply = assistantOrchestrator.chat(weddingId, principal.getUserId(), request.message());
        return new ChatResponse(reply);
    }

    @GetMapping("/history")
    public List<ChatMessageResponse> getHistory(
            @PathVariable Long weddingId,
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {
        return assistantOrchestrator.getChatHistory(weddingId, principal.getUserId());
    }
}