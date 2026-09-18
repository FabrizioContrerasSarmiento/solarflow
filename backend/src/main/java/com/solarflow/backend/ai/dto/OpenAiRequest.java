package com.solarflow.backend.ai.dto;

import java.util.List;

public class OpenAiRequest {

    private String model;
    private List<OpenAiMessage> messages;
    private Double temperature;

    public OpenAiRequest() {}

    public OpenAiRequest(String model, List<OpenAiMessage> messages, Double temperature) {
        this.model = model;
        this.messages = messages;
        this.temperature = temperature;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public List<OpenAiMessage> getMessages() {
        return messages;
    }

    public void setMessages(List<OpenAiMessage> messages) {
        this.messages = messages;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }
}

