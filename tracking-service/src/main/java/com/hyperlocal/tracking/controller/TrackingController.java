package com.hyperlocal.tracking.controller;

import com.hyperlocal.tracking.model.BookingTracking;
import com.hyperlocal.tracking.model.TrackingStatus;
import com.hyperlocal.tracking.service.TrackingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/tracking")
public class TrackingController {

    private static final Logger log = LoggerFactory.getLogger(TrackingController.class);

    @Autowired
    private TrackingService trackingService;

    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<?> getBookingTracking(@PathVariable Long bookingId) {
        log.info("GET request for tracking details of booking ID: {}", bookingId);
        try {
            BookingTracking tracking = trackingService.getBookingTracking(bookingId);
            return ResponseEntity.ok(tracking);
        } catch (Exception e) {
            log.error("Failed to query tracking for booking ID: {}: {}", bookingId, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/booking/{bookingId}/start")
    public ResponseEntity<?> startTracking(
            @PathVariable Long bookingId,
            @RequestParam Long providerId,
            @RequestParam Long customerId,
            @RequestParam double startLat,
            @RequestParam double startLon,
            @RequestParam double destLat,
            @RequestParam double destLon) {
        
        log.info("POST request to initialize tracking for booking ID: {}", bookingId);
        try {
            BookingTracking tracking = trackingService.startTracking(
                    bookingId, providerId, customerId, startLat, startLon, destLat, destLon);
            return ResponseEntity.status(HttpStatus.CREATED).body(tracking);
        } catch (Exception e) {
            log.error("Failed to start tracking for booking ID: {}: {}", bookingId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @PutMapping("/booking/{bookingId}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long bookingId, @RequestParam TrackingStatus status) {
        log.info("PUT request to update tracking status of booking ID: {} to {}", bookingId, status);
        try {
            BookingTracking saved = trackingService.updateStatus(bookingId, status);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            log.error("Failed to update tracking status for booking ID: {}: {}", bookingId, e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
