package com.circulink.service;

import com.circulink.dto.NotificationDto;
import com.circulink.enums.NotificationType;
import com.circulink.event.PickupLifecycleEvent;
import com.circulink.exception.InvalidRequestException;
import com.circulink.exception.ResourceNotFoundException;
import com.circulink.model.Notification;
import com.circulink.model.User;
import com.circulink.repository.NotificationRepository;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    /**
     * Observer pattern listener reacting to PickupLifecycleEvent domain events.
     */
    @EventListener
    public void onPickupLifecycleEvent(PickupLifecycleEvent event) {
        if (event.getRecipient() != null) {
            createNotification(event.getRecipient(), event.getPickupRequestId(),
                    event.getNotificationType(), event.getMessage());
        }
    }

    @Transactional
    public void createNotification(User user, Long pickupRequestId, NotificationType type, String message) {
        Notification notification = new Notification(user, pickupRequestId, type, message);
        notificationRepository.save(notification);
    }

    public List<NotificationDto> getUserNotifications(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(n -> new NotificationDto(
                        n.getId(),
                        n.getPickupRequestId(),
                        n.getNotificationType(),
                        n.getMessage(),
                        n.isRead(),
                        n.getCreatedAt()))
                .toList();
    }

    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    @Transactional
    public NotificationDto markAsRead(Long notificationId, Long currentUserId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", notificationId));

        if (!notification.getUser().getId().equals(currentUserId)) {
            throw new InvalidRequestException("Cannot modify another user's notification.");
        }

        notification.setRead(true);
        Notification saved = notificationRepository.save(notification);
        return new NotificationDto(
                saved.getId(),
                saved.getPickupRequestId(),
                saved.getNotificationType(),
                saved.getMessage(),
                saved.isRead(),
                saved.getCreatedAt()
        );
    }
}
