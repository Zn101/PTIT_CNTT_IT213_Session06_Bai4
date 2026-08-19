package btvn.it213_ss6_ex4.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/banking")
public class BankingAgentController {

    public static final String CHAT_MEMORY_CONVERSATION_ID_KEY = "chat_memory_conversation_id";

    private final ChatClient chatClient;

    public BankingAgentController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @PostMapping("/chat")
    public ResponseEntity<Map<String, Object>> chat(
            @RequestParam(value = "message") String message,
            @RequestParam(value = "conversationId", required = false) String conversationId) {

        if (conversationId == null || conversationId.isBlank()) {
            conversationId = UUID.randomUUID().toString();
        }

        String finalConversationId = conversationId;

        // Call ChatClient passing conversationId param for ChatMemory context retention
        String response = chatClient.prompt()
                .user(message)
                .advisors(advisorSpec -> advisorSpec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, finalConversationId))
                .call()
                .content();

        Map<String, Object> result = new HashMap<>();
        result.put("conversationId", finalConversationId);
        result.put("userMessage", message);
        result.put("agentResponse", response);

        return ResponseEntity.ok(result);
    }
}
