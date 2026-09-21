package com.solarflow.backend.ai.dto;

import java.util.List;

public class OpenRouterRequest {

    private String model;
    private List<OpenRouterMessage> messages;

    public OpenRouterRequest() {
    }

    public OpenRouterRequest(String model, List<OpenRouterMessage> messages) {
        this.model = model;
        this.messages = messages;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public List<OpenRouterMessage> getMessages() {
        return messages;
    }

    public void setMessages(List<OpenRouterMessage> messages) {
        this.messages = messages;
    }
}

