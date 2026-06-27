package com.hyperlocal.bookings.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class EventPublisher {

    private static final Logger log = LoggerFactory.getLogger(EventPublisher.class);

    @Autowired(required = false)
    private KafkaTemplate<String, String> kafkaTemplate;

    public void publishEvent(String topic, String message) {
        log.info("Publishing event to [{}] -> {}", topic, message);
        if (kafkaTemplate != null) {
            try {
                kafkaTemplate.send(topic, message);
                log.info("Successfully pushed to Kafka topic [{}]", topic);
            } catch (Exception e) {
                log.warn("Kafka broker offline! Failed to stream event: {}. Continuing local execution flow.", e.getMessage());
            }
        } else {
            log.info("KafkaTemplate unavailable. Logged event locally for simulation.");
        }
    }
}
