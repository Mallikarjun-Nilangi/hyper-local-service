package com.hyperlocal.notifications.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaEventListener {

    private static final Logger log = LoggerFactory.getLogger(KafkaEventListener.class);

    @Autowired
    private NotificationService notificationService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @KafkaListener(topics = "booking-events", groupId = "notification-group")
    public void consumeBookingEvent(String message) {
        log.info("Notification service caught booking event: {}", message);
        try {
            JsonNode node = objectMapper.readTree(message);
            Long bookingId = node.get("bookingId").asLong();
            Long customerId = node.get("customerId").asLong();
            String customerName = node.has("customerName") ? node.get("customerName").asText() : "Customer";
            Long providerId = node.get("providerId").asLong();
            String providerName = node.has("providerName") ? node.get("providerName").asText() : "Provider";
            String category = node.has("serviceCategory") ? node.get("serviceCategory").asText() : "Service";
            String status = node.get("status").asText();
            String action = node.get("action").asText();

            if ("CREATE".equals(action)) {
                // Customer alert
                notificationService.logNotification(
                    customerId, "CUSTOMER", 
                    "Your booking request #" + bookingId + " for " + category + " is pending provider acceptance.", 
                    "PUSH"
                );
                // Provider alert
                notificationService.logNotification(
                    providerId, "PROVIDER", 
                    "New service request from " + customerName + " for " + category + " (Booking #" + bookingId + ").", 
                    "SMS"
                );
            } else if ("UPDATE".equals(action)) {
                if ("ACCEPTED".equals(status)) {
                    notificationService.logNotification(
                        customerId, "CUSTOMER", 
                        providerName + " has accepted your booking request #" + bookingId + "!", 
                        "PUSH"
                    );
                } else if ("REJECTED".equals(status)) {
                    notificationService.logNotification(
                        customerId, "CUSTOMER", 
                        providerName + " declined your booking request #" + bookingId + ". Please choose another provider.", 
                        "PUSH"
                    );
                } else if ("COMPLETED".equals(status)) {
                    notificationService.logNotification(
                        customerId, "CUSTOMER", 
                        "Your service session #" + bookingId + " is complete! Please rate your provider.", 
                        "PUSH"
                    );
                    notificationService.logNotification(
                        providerId, "PROVIDER", 
                        "Earnings from booking #" + bookingId + " have been credited to your wallet.", 
                        "EMAIL"
                    );
                } else if ("CANCELLED".equals(status)) {
                    notificationService.logNotification(
                        providerId, "PROVIDER", 
                        "Booking #" + bookingId + " was cancelled by the customer.", 
                        "PUSH"
                    );
                }
            }
        } catch (Exception e) {
            log.error("Error logging notification for booking event: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "payment-events", groupId = "notification-group")
    public void consumePaymentEvent(String message) {
        log.info("Notification service caught payment event: {}", message);
        try {
            JsonNode node = objectMapper.readTree(message);
            Long bookingId = node.get("bookingId").asLong();
            Long customerId = node.get("customerId").asLong();
            Double amount = node.get("amount").asDouble();
            String paymentStatus = node.get("paymentStatus").asText();

            if ("PAID".equals(paymentStatus)) {
                notificationService.logNotification(
                    customerId, "CUSTOMER", 
                    "Payment of $" + amount + " for Booking #" + bookingId + " was processed successfully.", 
                    "PUSH"
                );
            }
        } catch (Exception e) {
            log.error("Error logging notification for payment event: {}", e.getMessage());
        }
    }
}
