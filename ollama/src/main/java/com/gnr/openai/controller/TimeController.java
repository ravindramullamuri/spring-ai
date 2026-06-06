package com.gnr.openai.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tools")
public class TimeController {
    private final ChatClient chatClient;

    public TimeController(@Qualifier("timeChatClient") ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping("/local-time")
    public ResponseEntity<String> getLocalTime(@RequestParam String username, @RequestParam String message) {
        String response = chatClient.prompt()
                .advisors(a -> a.param(
                        ChatMemory.CONVERSATION_ID,
                        username))
                .user(message)
                .call()
                .content();
        return ResponseEntity.ok(response);
    }
}
