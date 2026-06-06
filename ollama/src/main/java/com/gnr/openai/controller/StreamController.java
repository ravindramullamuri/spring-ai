package com.gnr.openai.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api")
public class StreamController {

    Logger logger = LoggerFactory.getLogger(StreamController.class);
    private final ChatClient chatClient;

    public StreamController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping(value = "/stream-chat")
    public Flux<String> chat(@RequestParam String message) {
        logger.info("Received message: {}", message);

        return chatClient.prompt()
                .user(message)
                .stream() // ✅ stream() directly — no .call() before it
                .content();
    }
}