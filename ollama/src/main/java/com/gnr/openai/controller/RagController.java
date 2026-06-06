package com.gnr.openai.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rag")
public class RagController {
        private final ChatClient chatClient;
        private final ChatClient webSearchChatClient;
        private final VectorStore vectorStore;
        @Value("classpath:/promptTemplates/systemRandomLoaderPrompt.st")
        private Resource systemRandomPromptTemplate;
        @Value("classpath:/promptTemplates/htFaqPrompt.st")
        private Resource htFaqPromptTemplate;

        public RagController(@Qualifier("chatMemoryClient") ChatClient chatClient,
                        @Qualifier("webSearchRAGChatClient") ChatClient webSearchChatClient,
                        @Qualifier("qdrant") VectorStore vectorStore) { // ← add @Qualifier("qdrant")
                this.chatClient = chatClient;
                this.vectorStore = vectorStore;
                this.webSearchChatClient = webSearchChatClient;
        }

        @GetMapping("/random/chat")
        public ResponseEntity<String> randomChat(@RequestHeader("username") String username,
                        @RequestParam("message") String message) {

                SearchRequest searchRequest = SearchRequest.builder().query(message).topK(3).similarityThreshold(0.5)
                                .build();
                List<Document> similarDocs = vectorStore.similaritySearch(searchRequest);
                String similarContext = similarDocs.stream()
                                .map(Document::getText)
                                .collect(Collectors.joining(System.lineSeparator()));
                String answer = chatClient.prompt()

                                .system(promptSystemSpec -> promptSystemSpec.text(systemRandomPromptTemplate)
                                                .param("documents", similarContext))

                                .advisors(a -> a.param(
                                                ChatMemory.CONVERSATION_ID,
                                                username))
                                .user(message)
                                .call().content();
                return ResponseEntity.ok(answer);

        }

        @GetMapping("/document/chat")
        public ResponseEntity<String> documentChat(@RequestHeader("username") String username,
                        @RequestParam("message") String message) {

                SearchRequest searchRequest = SearchRequest.builder().query(message).topK(3).similarityThreshold(0.5)
                                .build();
                List<Document> similarDocs = vectorStore.similaritySearch(searchRequest);
                String similarContext = similarDocs.stream()
                                .map(Document::getText)
                                .collect(Collectors.joining(System.lineSeparator()));
                String answer = chatClient.prompt()

                                .system(promptSystemSpec -> promptSystemSpec.text(htFaqPromptTemplate)
                                                .param("documents", similarContext))

                                .advisors(a -> a.param(
                                                ChatMemory.CONVERSATION_ID,
                                                username))
                                .user(message)
                                .call().content();
                return ResponseEntity.ok(answer);

        }

        @GetMapping("/dr/chat")
        public ResponseEntity<String> documentRetervieChat(@RequestHeader("username") String username,
                        @RequestParam("message") String message) {

                String answer = chatClient.prompt()
                                .advisors(a -> a.param(
                                                ChatMemory.CONVERSATION_ID,
                                                username))
                                .user(message)
                                .call().content();
                return ResponseEntity.ok(answer);

        }

        @GetMapping("/web-search/chat")
        public ResponseEntity<String> webSearchCaht(@RequestHeader("username") String username,
                        @RequestParam("message") String message) {

                String answer = webSearchChatClient.prompt()
                                .advisors(a -> a.param(
                                                ChatMemory.CONVERSATION_ID,
                                                username))
                                .user(message)
                                .call().content();
                return ResponseEntity.ok(answer);

        }

}
