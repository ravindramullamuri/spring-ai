package com.gnr.openai.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gnr.openai.tools.HelpDeskTools;

import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping("/api/tools")
public class HelpDeskController {
    private final ChatClient chatClient;
    private final HelpDeskTools helpDeskTools;
    Logger logger = LoggerFactory.getLogger(HelpDeskController.class);

    private HelpDeskController(@Qualifier("helpDeskChatClient") ChatClient chatClient, HelpDeskTools helpDeskTools) {
        this.chatClient = chatClient;
        this.helpDeskTools = helpDeskTools;
    }

    @GetMapping("/helpdesk")
    public ResponseEntity<String> helpDesk(@RequestHeader String username, @RequestParam String message) {
        logger.info("username @@@" + username);
        String answer = chatClient.prompt()
                .advisors((a) -> a.param(ChatMemory.CONVERSATION_ID, username))
                .user(message)
                .tools(t -> t
                        .callbacks(ToolCallbacks.from(helpDeskTools))
                        .context("username", username))
                .call()
                .content();

        return ResponseEntity.ok(answer);
    }
}
