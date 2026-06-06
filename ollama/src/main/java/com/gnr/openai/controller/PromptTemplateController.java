package com.gnr.openai.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PromptTemplateController {
    private ChatClient chatClient;

    private static final String PROMPT_TEMPLATE = "You are a helpful customer support assistant. Respond to the customer's message in a friendly and professional manner.\n"
            +
            "\n" +
            "Customer Name: {customerName}\n" +
            "Customer Message: {customerMessage}\n" +
            "\n" +
            "Please provide a helpful response to the customer's message.";

    public PromptTemplateController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping("/email")
    public String emailResponse(@RequestParam String customerName, @RequestParam String customerMessage) {
        return chatClient.prompt()
                .system("""
                            You are a helpful customer support assistant. Respond to the customer's message in a friendly and professional manner.
                        """)
                .user(promptTemplateSpec -> promptTemplateSpec
                        .text(PROMPT_TEMPLATE)
                        .param("customerName", customerName)
                        .param("customerMessage", customerMessage))
                .call()
                .content();
    }
}
