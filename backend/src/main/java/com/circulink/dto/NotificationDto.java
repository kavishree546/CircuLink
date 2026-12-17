package com.circulink.dto;

import com.circulink.enums.NotificationType;

import java.time.LocalDateTime;

public class NotificationDto {

    private Long id;
    private Long pickupRequestId;
    private NotificationType notificationType;
    private String message;
    private boolean read;
    private LocalDateTime createdAt;

    public NotificationDto(Long id, Long pickupRequestId, NotificationType notificationType,
                           String message, boolean read, LocalDateTime createdAt) {
        this.id = id;
        this.pickupRequestId = pickupRequestId;
        this.notificationType = notificationType;
        this.message = message;
        this.read = read;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getPickupRequestId() {
        return pickupRequestId;
    }

    public NotificationType getNotificationType() {
        return notificationType;
    }

    public String getMessage() {
        return message;
    }

    public boolean isRead() {
        return read;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
