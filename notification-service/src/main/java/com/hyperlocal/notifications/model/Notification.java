package com.hyperlocal.notifications.model;

import java.time.LocalDateTime;

public class Notification {
    private Long id;
    private Long recipientId;
    private String recipientRole;
    private String message;
    private String type; // SMS, EMAIL, PUSH
    private LocalDateTime timestamp;

    // Constructors
    public Notification() {}

    public Notification(Long id, Long recipientId, String recipientRole, String message, String type, LocalDateTime timestamp) {
        this.id = id;
        this.recipientId = recipientId;
        this.recipientRole = recipientRole;
        this.message = message;
        this.type = type;
        this.timestamp = timestamp;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getRecipientId() { return recipientId; }
    public void setRecipientId(Long recipientId) { this.recipientId = recipientId; }

    public String getRecipientRole() { return recipientRole; }
    public void setRecipientRole(String recipientRole) { this.recipientRole = recipientRole; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    // Static Builder Class
    public static NotificationBuilder builder() {
        return new NotificationBuilder();
    }

    public static class NotificationBuilder {
        private Long id;
        private Long recipientId;
        private String recipientRole;
        private String message;
        private String type;
        private LocalDateTime timestamp;

        public NotificationBuilder id(Long id) { this.id = id; return this; }
        public NotificationBuilder recipientId(Long recipientId) { this.recipientId = recipientId; return this; }
        public NotificationBuilder recipientRole(String recipientRole) { this.recipientRole = recipientRole; return this; }
        public NotificationBuilder message(String message) { this.message = message; return this; }
        public NotificationBuilder type(String type) { this.type = type; return this; }
        public NotificationBuilder timestamp(LocalDateTime timestamp) { this.timestamp = timestamp; return this; }

        public Notification build() {
            return new Notification(id, recipientId, recipientRole, message, type, timestamp);
        }
    }
}
