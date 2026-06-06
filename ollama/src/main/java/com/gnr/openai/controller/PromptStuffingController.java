package com.gnr.openai.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gnr.openai.advisor.TokenUsgaeAuditAdvisor;

@RestController
@RequestMapping("/api")
public class PromptStuffingController {
    private ChatClient chatClient;

    @Value("classpath:/promptTemplates/systemPromptTemplate.st")
    Resource systemPromptTemplate;

    public PromptStuffingController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping("/prompt-stuff")
    public String responsePromptStuffing(@RequestParam String message) {
        return chatClient.prompt()
                .system(systemPromptTemplate)
                .advisors(new TokenUsgaeAuditAdvisor())
                .user(message)
                .call()
                .content();
    }

}
