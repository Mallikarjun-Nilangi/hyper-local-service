package com.hyperlocal.bookings.controller;

import com.hyperlocal.bookings.model.Booking;
import com.hyperlocal.bookings.model.BookingStatus;
import com.hyperlocal.bookings.model.PaymentStatus;
import com.hyperlocal.bookings.service.BookingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {

    private static final Logger log = LoggerFactory.getLogger(BookingController.class);

    @Autowired
    private BookingService bookingService;

    @PostMapping
    public ResponseEntity<?> createBooking(@RequestBody Booking booking) {
        log.info("POST request to create booking for customer ID: {}", booking.getCustomerId());
        try {
            Booking saved = bookingService.createBooking(booking);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            log.error("Failed to process booking creation: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Booking>> getCustomerBookings(@PathVariable Long customerId) {
        log.info("GET request for bookings of customer ID: {}", customerId);
        return ResponseEntity.ok(bookingService.getCustomerBookings(customerId));
    }

    @GetMapping("/provider/{providerId}")
    public ResponseEntity<List<Booking>> getProviderBookings(@PathVariable Long providerId) {
        log.info("GET request for bookings of provider ID: {}", providerId);
        return ResponseEntity.ok(bookingService.getProviderBookings(providerId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Booking> getBookingById(@PathVariable Long id) {
        log.info("GET request for booking details of ID: {}", id);
        try {
            Booking booking = bookingService.getBookingById(id);
            return ResponseEntity.ok(booking);
        } catch (Exception e) {
            log.error("Failed to find booking ID: {}: {}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateBookingStatus(@PathVariable Long id, @RequestParam BookingStatus status) {
        log.info("PUT request to update status of booking ID: {} to {}", id, status);
        try {
            Booking saved = bookingService.updateBookingStatus(id, status);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            log.error("Failed to update status for booking ID: {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}/payment")
    public ResponseEntity<?> updatePaymentStatus(@PathVariable Long id, @RequestParam PaymentStatus status) {
        log.info("PUT request to update payment of booking ID: {} to {}", id, status);
        try {
            Booking saved = bookingService.updatePaymentStatus(id, status);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            log.error("Failed to update payment status for booking ID: {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
