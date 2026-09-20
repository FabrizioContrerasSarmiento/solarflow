package com.solarflow.backend.ai.dto;

import java.util.ArrayList;
import java.util.List;

public class GeminiContent {
    private String role;
    private List<GeminiPart> parts = new ArrayList<>();

    public GeminiContent() {}

    public GeminiContent(String role, String text) {
        this.role = role;
        this.parts.add(new GeminiPart(text));
    }

    public GeminiContent(String role, List<GeminiPart> parts) {
        this.role = role;
        this.parts = parts;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public List<GeminiPart> getParts() {
        return parts;
    }

    public void setParts(List<GeminiPart> parts) {
        this.parts = parts;
    }
}

