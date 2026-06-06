package com.gnr.openai.config;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.gnr.openai.advisor.TokenUsgaeAuditAdvisor;
import com.gnr.openai.constants.OllamaConstants;

@Configuration
public class ChatClientConfig {
    @Bean
    public ChatClient chatClient(ChatClient.Builder chatClientBuilder) {
        var options = OllamaChatOptions.builder()
                .model("llama3.2")
                .temperature((double) 0.7f)
                .maxTokens(50);
        return chatClientBuilder
                .defaultAdvisors(List.of(new SimpleLoggerAdvisor(), new TokenUsgaeAuditAdvisor()))
                .defaultSystem(OllamaConstants.DEFAULT_SYSTEM_PROMPT)
                .defaultOptions(options)
                .build();
    }
}