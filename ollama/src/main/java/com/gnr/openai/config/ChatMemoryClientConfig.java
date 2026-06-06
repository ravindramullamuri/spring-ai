package com.gnr.openai.config;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.preretrieval.query.transformation.TranslationQueryTransformer;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatMemoryClientConfig {

        @Bean("chatMemoryClient")
        public ChatClient chatMemoryClient(ChatClient.Builder chatClientBuilder, ChatMemory chatMemory,
                        RetrievalAugmentationAdvisor retrievalAugmentationAdvisor) {

                Advisor loggerAdvisor = new SimpleLoggerAdvisor();
                Advisor memoryAdvisor = MessageChatMemoryAdvisor
                                .builder(chatMemory)
                                .build();
                return chatClientBuilder
                                .defaultAdvisors(List.of(loggerAdvisor, memoryAdvisor, retrievalAugmentationAdvisor))
                                .build();
        }

        @Bean
        RetrievalAugmentationAdvisor retrievalAugmentationAdvisor(VectorStore vectorStore,
                        ChatClient.Builder chatClientBuilder) {
                return RetrievalAugmentationAdvisor.builder()
                                .queryTransformers(TranslationQueryTransformer.builder()
                                                .chatClientBuilder(chatClientBuilder.clone()).targetLanguage("en")
                                                .build())
                                .documentRetriever(VectorStoreDocumentRetriever.builder().vectorStore(vectorStore)
                                                .topK(3).similarityThreshold(0.5).build())
                                .build();
        }
}
