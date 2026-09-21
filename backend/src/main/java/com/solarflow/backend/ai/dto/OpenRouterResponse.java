package com.solarflow.backend.ai.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OpenRouterResponse {

    private String id;
    private List<Choice> choices;

    public OpenRouterResponse() {
    }

    public OpenRouterResponse(String id, List<Choice> choices) {
        this.id = id;
        this.choices = choices;
    }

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

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Choice {
        private OpenRouterMessage message;
        private String finishReason;

        public Choice() {
        }

        public Choice(OpenRouterMessage message) {
            this.message = message;
        }

        public OpenRouterMessage getMessage() {
            return message;
        }

        public void setMessage(OpenRouterMessage message) {
            this.message = message;
        }

        public String getFinishReason() {
            return finishReason;
        }

        public void setFinishReason(String finishReason) {
            this.finishReason = finishReason;
        }
    }
}

