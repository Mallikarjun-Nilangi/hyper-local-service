package com.hyperlocal.notifications.service;

import com.hyperlocal.notifications.model.Notification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class NotificationService {

    private final List<Notification> notificationLog = Collections.synchronizedList(new ArrayList<>());
    private final AtomicLong idGenerator = new AtomicLong(1);

    public void logNotification(Long recipientId, String role, String message, String type) {
        Notification notification = Notification.builder()
                .id(idGenerator.getAndIncrement())
                .recipientId(recipientId)
                .recipientRole(role)
                .message(message)
                .type(type)
                .timestamp(LocalDateTime.now())
                .build();
        
        // Keep logs bounded to last 100 items
        if (notificationLog.size() > 100) {
            notificationLog.remove(0);
        }
        notificationLog.add(notification);
    }

    public List<Notification> getNotifications() {
        List<Notification> copy = new ArrayList<>(notificationLog);
        Collections.reverse(copy);
        return copy;
    }

    public List<Notification> getNotificationsForUser(Long userId) {
        List<Notification> filtered = new ArrayList<>();
        synchronized (notificationLog) {
            for (Notification n : notificationLog) {
                if (n.getRecipientId().equals(userId)) {
                    filtered.add(n);
                }
            }
        }
        Collections.reverse(filtered);
        return filtered;
    }
}
