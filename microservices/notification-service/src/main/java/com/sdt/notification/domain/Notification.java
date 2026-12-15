package com.sdt.notification.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long sessionId;
    private String userEmail;
    private String eventType;

    @Column(length = 1000)
    private String message;

    private Instant receivedAt = Instant.now();

    protected Notification() {
    }

    public Notification(Long sessionId, String userEmail, String eventType, String message) {
        this.sessionId = sessionId;
        this.userEmail = userEmail;
        this.eventType = eventType;
        this.message = message;
    }

    public Long getId() {
        return id;
    }

    public Long getSessionId() {
        return sessionId;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public String getEventType() {
        return eventType;
    }

    public String getMessage() {
        return message;
    }

    public Instant getReceivedAt() {
        return receivedAt;
    }
}

