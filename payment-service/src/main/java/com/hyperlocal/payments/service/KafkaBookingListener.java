package com.hyperlocal.payments.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaBookingListener {

    private static final Logger log = LoggerFactory.getLogger(KafkaBookingListener.class);
    
    @Autowired
    private WalletService walletService;
    
    private final ObjectMapper objectMapper = new ObjectMapper();

    @KafkaListener(topics = "booking-events", groupId = "payment-group")
    public void consumeBookingEvent(String message) {
        log.info("Payment service caught booking event: {}", message);
        try {
            JsonNode node = objectMapper.readTree(message);
            if (node.has("status")) {
                String status = node.get("status").asText();
                if ("COMPLETED".equals(status)) {
                    Long bookingId = node.get("bookingId").asLong();
                    Long customerId = node.get("customerId").asLong();
                    Long providerId = node.get("providerId").asLong();
                    Double amount = node.get("amount").asDouble();
                    
                    log.info("Processing auto-transfer for completed Booking #{} (Cost: {})", bookingId, amount);
                    boolean success = walletService.processPayment(customerId, providerId, amount, bookingId);
                    if (success) {
                        log.info("Auto-transfer successful for booking #{}", bookingId);
                    } else {
                        log.warn("Auto-transfer failed for booking #{} (Insufficent balance or wallet error)", bookingId);
                    }
                }
            }
        } catch (Exception e) {
            log.error("Error parsing booking event inside Payment listener: {}", e.getMessage());
        }
    }
}
