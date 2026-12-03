package com.traverse.protocoladapter.web;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Temporary diagnostic endpoint used only to verify the ChatClient -> Ollama
 * wiring during setup. Will be replaced by the actual agent endpoints in later phases.
 */
@RestController
public class AiPingController {

    private final ChatClient chatClient;

    public AiPingController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping("/api/ai/ping")
    public String ping(@RequestParam(defaultValue = "Briefly introduce yourself.") String prompt) {
        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }
}
