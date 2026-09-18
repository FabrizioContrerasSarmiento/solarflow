package com.solarflow.backend.ai.dto;

import java.time.Instant;

public class AiChatResponse {

    private String message;
    private String conversationId;
    private String intent;
    private String timestamp;

    public AiChatResponse() {}

    public AiChatResponse(String message, String conversationId, String intent) {
        this.message = message;
        this.conversationId = conversationId;
        this.intent = intent;
        this.timestamp = Instant.now().toString();
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getConversationId() {
        return conversationId;
    }

    public void setConversationId(String conversationId) {
        this.conversationId = conversationId;
    }

    public String getIntent() {
        return intent;
    }

    public void setIntent(String intent) {
        this.intent = intent;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
}

