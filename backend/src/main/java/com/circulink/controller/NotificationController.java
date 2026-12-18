package com.circulink.controller;

import com.circulink.dto.NotificationDto;
import com.circulink.service.NotificationService;
import com.circulink.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notifications", description = "In-app notifications for pickup events")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserService userService;

    public NotificationController(NotificationService notificationService, UserService userService) {
        this.notificationService = notificationService;
        this.userService = userService;
    }

    @GetMapping
    @Operation(summary = "List user notifications and unread count")
    public ResponseEntity<Map<String, Object>> getNotifications(Authentication auth) {
        Long userId = userService.getByUsername(auth.getName()).getId();
        List<NotificationDto> items = notificationService.getUserNotifications(userId);
        long unread = notificationService.getUnreadCount(userId);
        return ResponseEntity.ok(Map.of(
                "unreadCount", unread,
                "notifications", items
        ));
    }

    @PatchMapping("/{id}/read")
    @Operation(summary = "Mark a notification as read")
    public ResponseEntity<NotificationDto> markRead(@PathVariable Long id, Authentication auth) {
        Long userId = userService.getByUsername(auth.getName()).getId();
        return ResponseEntity.ok(notificationService.markAsRead(id, userId));
    }
}
