package com.solarflow.backend.ai.dto;

import java.util.List;

public class GeminiResponse {

    private List<Candidate> candidates;

    public GeminiResponse() {}

    public GeminiResponse(List<Candidate> candidates) {
        this.candidates = candidates;
    }

    public List<Candidate> getCandidates() {
        return candidates;
    }

    public void setCandidates(List<Candidate> candidates) {
        this.candidates = candidates;
    }

    public static class Candidate {
        private GeminiContent content;

        public Candidate() {}

        public Candidate(GeminiContent content) {
            this.content = content;
        }

        public GeminiContent getContent() {
            return content;
        }

        public void setContent(GeminiContent content) {
            this.content = content;
        }
    }
}

