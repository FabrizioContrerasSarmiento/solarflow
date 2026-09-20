package com.solarflow.backend.ai.dto;

import java.util.ArrayList;
import java.util.List;

public class GeminiSystemInstruction {
    private List<GeminiPart> parts = new ArrayList<>();

    public GeminiSystemInstruction() {}

    public GeminiSystemInstruction(String systemPrompt) {
        this.parts.add(new GeminiPart(systemPrompt));
    }

    public List<GeminiPart> getParts() {
        return parts;
    }

    public void setParts(List<GeminiPart> parts) {
        this.parts = parts;
    }
}

