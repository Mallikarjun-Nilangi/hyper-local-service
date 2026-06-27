package com.hyperlocal.users.controller;

import com.hyperlocal.users.model.AvailabilityStatus;
import com.hyperlocal.users.model.ProviderProfile;
import com.hyperlocal.users.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/users/providers")
public class ProviderController {

    private static final Logger log = LoggerFactory.getLogger(ProviderController.class);

    @Autowired
    private UserService userService;

    @GetMapping("/search")
    public ResponseEntity<?> searchProviders(
            @RequestParam(required = false) String category,
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(defaultValue = "15.0") double radius) {

        log.info("Received provider search query: Category: {}, GPS: ({}, {}), Radius: {}km", category, lat, lon, radius);
        try {
            List<Map<String, Object>> list = userService.searchProviders(category, lat, lon, radius);
            return ResponseEntity.ok(list);
        } catch (Exception e) {
            log.error("Failed to query service providers: {}", e.getMessage());
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    @GetMapping("/{userId}")
    public ResponseEntity<?> getProviderProfile(@PathVariable Long userId) {
        log.info("Received GET request for provider user ID: {}", userId);
        try {
            ProviderProfile profile = userService.getProviderProfile(userId);
            return ResponseEntity.ok(profile);
        } catch (Exception e) {
            log.error("Failed to fetch provider profile for user ID: {}: {}", userId, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{userId}/status")
    public ResponseEntity<?> updateAvailability(@PathVariable Long userId, @RequestParam AvailabilityStatus status) {
        log.info("Received PUT status request: User ID: {}, Status: {}", userId, status);
        try {
            ProviderProfile updated = userService.updateAvailability(userId, status);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            log.error("Failed to update status for provider user ID: {}: {}", userId, e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{userId}/location")
    public ResponseEntity<?> updateLocation(@PathVariable Long userId, @RequestParam double lat, @RequestParam double lon) {
        log.info("Received PUT coordinate request: User ID: {}, coordinates: ({}, {})", userId, lat, lon);
        try {
            ProviderProfile updated = userService.updateLocation(userId, lat, lon);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            log.error("Failed to update location for provider user ID: {}: {}", userId, e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{userId}/kyc")
    public ResponseEntity<?> submitKyc(@PathVariable Long userId, @RequestParam String documentUrl) {
        log.info("Received PUT KYC document request: User ID: {}", userId);
        try {
            ProviderProfile updated = userService.submitKyc(userId, documentUrl);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            log.error("Failed to submit KYC for provider user ID: {}: {}", userId, e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/kyc/pending")
    public ResponseEntity<?> getPendingKyc() {
        log.info("Received GET pending KYC list request");
        try {
            List<ProviderProfile> list = userService.getPendingKyc();
            return ResponseEntity.ok(list);
        } catch (Exception e) {
            log.error("Failed to retrieve pending KYC list: {}", e.getMessage());
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    @PutMapping("/{userId}/kyc/approve")
    public ResponseEntity<?> approveKyc(@PathVariable Long userId, @RequestParam boolean approve) {
        log.info("Received PUT KYC approval request: User ID: {}, Approve: {}", userId, approve);
        try {
            ProviderProfile updated = userService.approveKyc(userId, approve);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            log.error("Failed to process KYC approval for user ID: {}: {}", userId, e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
