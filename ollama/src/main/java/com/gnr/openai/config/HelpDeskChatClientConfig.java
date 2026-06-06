package com.gnr.openai.config;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import com.gnr.openai.advisor.TokenUsgaeAuditAdvisor;
import com.gnr.openai.tools.TimeTool;

@Configuration
public class HelpDeskChatClientConfig {
    @Value("classpath:promptTemplates/helpDeskSystemPromptTemplate.st")
    private Resource helpDeskResource;

    @Bean("helpDeskChatClient")
    public ChatClient chatClient(ChatClient.Builder chatClientBuilder, ChatMemory chatMemory, TimeTool timeTool) {
        Advisor loggerAdvisor = new SimpleLoggerAdvisor();
        Advisor memoryAdvisor = MessageChatMemoryAdvisor
                .builder(chatMemory)
                .build();
        Advisor tokenUsageAdvisor = new TokenUsgaeAuditAdvisor();
        return chatClientBuilder
                .defaultTools(timeTool)
                .defaultSystem(helpDeskResource)
                .defaultAdvisors(List.of(loggerAdvisor, memoryAdvisor, tokenUsageAdvisor))
                .build();
    }
}