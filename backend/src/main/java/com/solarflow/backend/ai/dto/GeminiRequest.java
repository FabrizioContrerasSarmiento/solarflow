package com.solarflow.backend.ai.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class GeminiRequest {

    @JsonProperty("system_instruction")
    private GeminiSystemInstruction systemInstruction;

    private List<GeminiContent> contents;

    private GeminiGenerationConfig generationConfig;

    public GeminiRequest() {}

    public GeminiRequest(GeminiSystemInstruction systemInstruction, List<GeminiContent> contents, GeminiGenerationConfig generationConfig) {
        this.systemInstruction = systemInstruction;
        this.contents = contents;
        this.generationConfig = generationConfig;
    }

    public GeminiSystemInstruction getSystemInstruction() {
        return systemInstruction;
    }

    public void setSystemInstruction(GeminiSystemInstruction systemInstruction) {
        this.systemInstruction = systemInstruction;
    }

    public List<GeminiContent> getContents() {
        return contents;
    }

    public void setContents(List<GeminiContent> contents) {
        this.contents = contents;
    }

    public GeminiGenerationConfig getGenerationConfig() {
        return generationConfig;
    }

    public void setGenerationConfig(GeminiGenerationConfig generationConfig) {
        this.generationConfig = generationConfig;
    }
}

