package com.hyperlocal.payments.controller;

import com.hyperlocal.payments.model.Wallet;
import com.hyperlocal.payments.service.WalletService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);

    @Autowired
    private WalletService walletService;

    @GetMapping("/wallet/{userId}")
    public ResponseEntity<Wallet> getWallet(@PathVariable Long userId) {
        log.info("GET request for wallet of user ID: {}", userId);
        return ResponseEntity.ok(walletService.getOrCreateWallet(userId));
    }

    @PostMapping("/wallet/{userId}/topup")
    public ResponseEntity<Wallet> topUpWallet(@PathVariable Long userId, @RequestParam Double amount) {
        log.info("POST request to top-up user ID: {} wallet with amount: {}", userId, amount);
        try {
            Wallet wallet = walletService.topUp(userId, amount);
            return ResponseEntity.ok(wallet);
        } catch (Exception e) {
            log.error("Top-up request failed for user ID: {}: {}", userId, e.getMessage(), e);
            throw e;
        }
    }

    @GetMapping("/wallet/{userId}/transactions")
    public ResponseEntity<?> getTransactions(@PathVariable Long userId) {
        log.info("GET request for transaction history of user ID: {}", userId);
        return ResponseEntity.ok(walletService.getTransactions(userId));
    }

    @PostMapping("/charge")
    public ResponseEntity<?> chargeBooking(
            @RequestParam Long customerId,
            @RequestParam Long providerId,
            @RequestParam Double amount,
            @RequestParam Long bookingId) {
        
        log.info("POST request to charge booking #{} for amount {} (Cust ID: {} -> Prov ID: {})", 
                bookingId, amount, customerId, providerId);
        
        try {
            boolean success = walletService.processPayment(customerId, providerId, amount, bookingId);
            Map<String, Object> response = new HashMap<>();
            if (success) {
                log.info("Payment transaction processed successfully for booking #{}", bookingId);
                response.put("status", "SUCCESS");
                response.put("message", "Payment processed successfully");
                return ResponseEntity.ok(response);
            } else {
                log.warn("Payment charge failed: Insufficient wallet balance for customer ID: {}", customerId);
                response.put("status", "FAILED");
                response.put("message", "Insufficient wallet balance");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            log.error("Exception occurred during payment charge processing: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }
}
