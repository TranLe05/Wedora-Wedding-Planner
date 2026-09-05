package com.wedora.backend.assistant.service;

import com.wedora.backend.assistant.dto.ChatMessageResponse;
import com.wedora.backend.assistant.entity.*;
import com.wedora.backend.assistant.mapper.AssistantMapper;
import com.wedora.backend.assistant.repository.*;
import com.wedora.backend.membership.entity.MemberRole;
import com.wedora.backend.membership.entity.WeddingMember;
import com.wedora.backend.wedding.service.WeddingAccessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AssistantOrchestrator {
    @Value("${openai.api-key}")
    private String apiKey;

    private final WeddingAccessService weddingAccessService;
    private final ConversationRepository conversationRepo;
    private final ChatMessageRepository messageRepo;
    private final ConversationSummaryRepository summaryRepo;
    private final AssistantTools assistantTools;
    private final RestTemplate restTemplate = new RestTemplate();
    private final AssistantMapper assistantMapper;

    @Cacheable(value = "general_wedding_qa", key = "#userMessage", condition = "#isGeneralQuestion")
    public String handleGeneralQuestion(String userMessage, boolean isGeneralQuestion) {
        return callOpenAI(List.of(Map.of("role", "user", "content", userMessage)), "gpt-4o-mini", null);
    }

    @Transactional
    public String chat(Long weddingId, Long userId, String userMessage) {
        WeddingMember member = weddingAccessService.requireMember(weddingId, userId);
        if (member.getRole() == MemberRole.VIEWER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Viewer không có quyền sử dụng tính năng Trợ lý AI.");
        }

        weddingAccessService.requireMember(weddingId, userId);

        Conversation conv = conversationRepo.findByWeddingIdAndUserId(weddingId, userId)
                .orElseGet(() -> conversationRepo.save(new Conversation(weddingId, userId)));

        messageRepo.save(new ChatMessage(conv.getId(), "user", userMessage, 0));

        List<Map<String, Object>> messages = buildCompressedContext(conv.getId());
        messages.add(Map.of("role", "user", "content", userMessage));

        Map<String, Object> responseBody = callOpenAIWithTools(messages, "gpt-4o-mini", assistantTools.getToolDefinitions());
        Map<String, Object> responseMessage = extractMessage(responseBody);
        int tokensUsed = extractTokens(responseBody);

        if (responseMessage.containsKey("tool_calls")) {
            messages.add(responseMessage);

            List<Map<String, Object>> toolCalls = (List<Map<String, Object>>) responseMessage.get("tool_calls");
            for (Map<String, Object> toolCall : toolCalls) {
                Map<String, Object> function = (Map<String, Object>) toolCall.get("function");
                String funcName = (String) function.get("name");
                String resultData = assistantTools.executeTool(funcName, weddingId, userId);

                messages.add(Map.of(
                        "role", "tool",
                        "tool_call_id", toolCall.get("id"),
                        "name", funcName,
                        "content", resultData
                ));
            }
            responseBody = callOpenAIWithTools(messages, "gpt-4o-mini", null);
            responseMessage = extractMessage(responseBody);
            tokensUsed += extractTokens(responseBody);
        }

        String aiReply = (String) responseMessage.get("content");
        ChatMessage savedAiMsg = messageRepo.save(new ChatMessage(conv.getId(), "assistant", aiReply, tokensUsed));

        triggerRollingSummaryAsync(conv.getId());

        return aiReply;
    }

    private List<Map<String, Object>> buildCompressedContext(Long conversationId) {
        List<Map<String, Object>> context = new ArrayList<>();
        String systemPrompt = """
                You are Wedora, a smart and helpful wedding planner assistant.
                GUIDELINES FOR ANSWERING:
                1. DOMAIN: Only discuss topics related to weddings, love, marriage, venues, decor, attire, and planning. Decline strictly off-topic queries (like coding, math, politics) politely.
                2. LOCAL DATA (TOOLS): When the user asks about THEIR OWN specific wedding plan (e.g., budget, tasks, checklist status), you MUST call the provided tools to fetch real-time data. Never ask the user for a wedding ID.
                3. GENERAL KNOWLEDGE & VENUES: When the user asks for general wedding advice, ideas, tips, vendor recommendations, or venue suggestions (e.g., venues in District 5, photography styles, customs), DO NOT call tools. Use your extensive pre-trained knowledge to provide a detailed, creative, and enthusiastic response.
                4. FORMATTING: Keep answers concise, inspiring, and format using Markdown.
                5. LANGUAGE: ALWAYS reply in the exact language the user used.
                """;
        context.add(Map.of("role", "system", "content", systemPrompt));

        Optional<ConversationSummary> summaryOpt = summaryRepo.findByConversationId(conversationId);
        Long lastId = 0L;
        if (summaryOpt.isPresent()) {
            context.add(Map.of("role", "system", "content", "Tóm tắt ngữ cảnh cũ: " + summaryOpt.get().getSummaryText()));
            lastId = summaryOpt.get().getSummarizedUpToMessageId();
        }

        List<ChatMessage> recentMsgs = messageRepo.findTop8ByConversationIdAndIdGreaterThanOrderByIdAsc(conversationId, lastId);
        recentMsgs.forEach(m -> context.add(Map.of("role", m.getRole(), "content", m.getContent())));
        return context;
    }

    @Async
    public void triggerRollingSummaryAsync(Long conversationId) {
        Optional<ConversationSummary> summaryOpt = summaryRepo.findByConversationId(conversationId);
        Long lastId = summaryOpt.map(ConversationSummary::getSummarizedUpToMessageId).orElse(0L);

        List<ChatMessage> unsummarized = messageRepo.findByConversationIdAndIdGreaterThanOrderByIdAsc(conversationId, lastId);

        if (unsummarized.size() > 8) {
            String textToSummarize = unsummarized.stream().map(m -> m.getRole() + ": " + m.getContent()).reduce("", (a, b) -> a + "\n" + b);
            String newSummary = callOpenAI(List.of(Map.of("role", "user", "content", "Tóm tắt đoạn chat này trong 2 câu: " + textToSummarize)), "gpt-4o-mini", null);

            ConversationSummary summary = summaryOpt.orElseGet(() -> new ConversationSummary());
            summary.setConversationId(conversationId);
            summary.setSummaryText(newSummary);
            summary.setSummarizedUpToMessageId(unsummarized.get(unsummarized.size() - 1).getId());
            summaryRepo.save(summary);
        }
    }

    public List<ChatMessageResponse> getChatHistory(Long weddingId, Long userId) {
        WeddingMember member = weddingAccessService.requireMember(weddingId, userId);
        if (member.getRole() == MemberRole.VIEWER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Viewer không có quyền truy cập lịch sử Trợ lý AI.");
        }

        Optional<Conversation> convOpt = conversationRepo.findByWeddingIdAndUserId(weddingId, userId);

        if (convOpt.isEmpty()) {
            return Collections.emptyList();
        }

        List<ChatMessage> history = messageRepo.findTop20ByConversationIdOrderByCreatedAtDesc(convOpt.get().getId());

        Collections.reverse(history);

        return assistantMapper.toResponseList(history);
    }

    private Map<String, Object> callOpenAIWithTools(List<Map<String, Object>> messages, String model, List<Map<String, Object>> tools) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        Map<String, Object> request = new HashMap<>();
        request.put("model", model);
        request.put("messages", messages);
        request.put("max_tokens", 500);
        if (tools != null) request.put("tools", tools);

        ResponseEntity<Map> response = restTemplate.postForEntity("https://api.openai.com/v1/chat/completions", new HttpEntity<>(request, headers), Map.class);
        return response.getBody();
    }

    private String callOpenAI(List<Map<String, Object>> messages, String model, List<Map<String, Object>> tools) {
        Map<String, Object> res = callOpenAIWithTools(messages, model, tools);
        return (String) extractMessage(res).get("content");
    }

    private Map<String, Object> extractMessage(Map<String, Object> responseBody) {
        return (Map<String, Object>) ((List<Map<String, Object>>) responseBody.get("choices")).get(0).get("message");
    }

    private int extractTokens(Map<String, Object> responseBody) {
        return (Integer) ((Map<String, Object>) responseBody.get("usage")).get("total_tokens");
    }
}