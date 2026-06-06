package com.gnr.openai.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api")
public class ChatMemoryController {
    Logger logger = LoggerFactory.getLogger(ChatMemoryController.class);
    private final ChatClient chatClient;
    @Value("classpath:/promptTemplates/hearThriveTemplate.st")
    Resource systemPromptTemplate;

    public ChatMemoryController(@Qualifier("chatMemoryClient") ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping("/chat-memory")
    public ResponseEntity<String> chatWithMemory(@RequestParam String username, @RequestParam String message) {
        logger.info("Message received: {}", message);
        String response = chatClient.prompt()
                .user(message)
                .advisors(a -> a.param(
                        ChatMemory.CONVERSATION_ID,
                        username))
                .call()
                .content();
        logger.info("Response with memory: {}", response);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/chat-memory-system-prompt")
    public ResponseEntity<String> chatHTMemory(@RequestParam String message) {
        logger.info("Message received: {}", message);
        String response = chatClient.prompt()
                .user(message)
                .advisors(a -> a.param(
                        ChatMemory.CONVERSATION_ID,
                        "defaultUser"))
                .system(systemPromptTemplate)
                .call()
                .content();
        logger.info("Response with memory: {}", response);
        return ResponseEntity.ok(response);
    }

    @GetMapping(value = "/heartthrive-chat")
    public ResponseEntity<Flux<String>> chatHTMemory(
            @RequestParam String message,
            @RequestParam(defaultValue = "defaultUser") String conversationId) {

        logger.info("Message received: {}", message);

        Flux<String> response = chatClient.prompt()
                .system(systemPromptTemplate)
                .user(message)
                .advisors(a -> a.param(
                        ChatMemory.CONVERSATION_ID,
                        conversationId))
                .stream()
                .content();

        return ResponseEntity.ok(response);
    }

}
