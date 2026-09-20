package com.solarflow.backend.ai.dto;

public class GeminiGenerationConfig {
    private Double temperature;
    private Integer maxOutputTokens;

    public GeminiGenerationConfig() {}

    public GeminiGenerationConfig(Double temperature, Integer maxOutputTokens) {
        this.temperature = temperature;
        this.maxOutputTokens = maxOutputTokens;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public Integer getMaxOutputTokens() {
        return maxOutputTokens;
    }

    public void setMaxOutputTokens(Integer maxOutputTokens) {
        this.maxOutputTokens = maxOutputTokens;
    }
}

