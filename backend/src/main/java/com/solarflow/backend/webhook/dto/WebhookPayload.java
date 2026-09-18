package com.solarflow.backend.webhook.dto;

import java.time.Instant;
import java.util.UUID;

public class WebhookPayload<T> {
    private String event;
    private String eventId;
    private String timestamp;
    private String source;
    private String version;
    private T data;

    public WebhookPayload() {}

    public WebhookPayload(String event, T data) {
        this.event = event;
        this.eventId = UUID.randomUUID().toString();
        this.timestamp = Instant.now().toString();
        this.source = "solarflow";
        this.version = "1";
        this.data = data;
    }

    public String getEvent() { return event; }
    public void setEvent(String event) { this.event = event; }

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }

    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
}

