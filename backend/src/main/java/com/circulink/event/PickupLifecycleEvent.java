package com.circulink.event;

import com.circulink.enums.NotificationType;
import com.circulink.model.User;

/**
 * Domain event published on pickup lifecycle changes (Observer Pattern via Spring Events).
 */
public class PickupLifecycleEvent {

    private final User recipient;
    private final Long pickupRequestId;
    private final NotificationType notificationType;
    private final String message;

    public PickupLifecycleEvent(User recipient, Long pickupRequestId,
                                NotificationType notificationType, String message) {
        this.recipient = recipient;
        this.pickupRequestId = pickupRequestId;
        this.notificationType = notificationType;
        this.message = message;
    }

    public User getRecipient() {
        return recipient;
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
}
