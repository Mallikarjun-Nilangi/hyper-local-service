package com.hyperlocal.notifications.controller;

import com.hyperlocal.notifications.model.Notification;
import com.hyperlocal.notifications.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping
    public ResponseEntity<List<Notification>> getAllNotifications() {
        return ResponseEntity.ok(notificationService.getNotifications());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Notification>> getUserNotifications(@PathVariable Long userId) {
        return ResponseEntity.ok(notificationService.getNotificationsForUser(userId));
    }

    @PostMapping("/send")
    public ResponseEntity<?> sendNotification(
            @RequestParam Long recipientId,
            @RequestParam String role,
            @RequestParam String message,
            @RequestParam(defaultValue = "PUSH") String type) {
        
        notificationService.logNotification(recipientId, role, message, type);
        return ResponseEntity.ok("Notification logged successfully");
    }
}
