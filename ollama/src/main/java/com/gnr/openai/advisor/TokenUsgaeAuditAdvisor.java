package com.gnr.openai.advisor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;

public class TokenUsgaeAuditAdvisor implements CallAdvisor {
    Logger logger = LoggerFactory.getLogger(TokenUsgaeAuditAdvisor.class);

    @Override
    public String getName() {
        return "TokenUsageAuditAdvisor";
    }

    @Override
    public int getOrder() {
        return 1;
    }

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest, CallAdvisorChain callAdvisorChain) {
        ChatClientResponse response = callAdvisorChain.nextCall(chatClientRequest);
        ChatResponse chatResponse = response.chatResponse();
        if (chatResponse.getMetadata() != null) {
            Usage useage = chatResponse.getMetadata().getUsage();
            if (useage != null) {
                logger.info("Useage  Details : {} ", useage.toString());
            }
        }
        return response;
    }

}
