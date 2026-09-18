package com.solarflow.backend.ai.dto;

import java.util.List;

public class OpenAiResponse {

    private String id;
    private List<Choice> choices;

    public OpenAiResponse() {}

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public List<Choice> getChoices() {
        return choices;
    }

    public void setChoices(List<Choice> choices) {
        this.choices = choices;
    }

    public static class Choice {
        private OpenAiMessage message;

        public Choice() {}

        public OpenAiMessage getMessage() {
            return message;
        }

        public void setMessage(OpenAiMessage message) {
            this.message = message;
        }
    }
}

