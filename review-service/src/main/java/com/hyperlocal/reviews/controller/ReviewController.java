package com.hyperlocal.reviews.controller;

import com.hyperlocal.reviews.model.Review;
import com.hyperlocal.reviews.service.ReviewService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/reviews")
public class ReviewController {

    private static final Logger log = LoggerFactory.getLogger(ReviewController.class);

    @Autowired
    private ReviewService reviewService;

    @PostMapping
    public ResponseEntity<?> createReview(@RequestBody Review review) {
        log.info("POST request to submit review for booking ID: {}", review.getBookingId());
        try {
            Review saved = reviewService.createReview(review);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            log.error("Failed to submit review in controller: {}", e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/provider/{providerId}")
    public ResponseEntity<List<Review>> getProviderReviews(@PathVariable Long providerId) {
        log.info("GET request for reviews list of provider ID: {}", providerId);
        return ResponseEntity.ok(reviewService.getProviderReviews(providerId));
    }

    @GetMapping("/provider/{providerId}/average")
    public ResponseEntity<?> getAverageRating(@PathVariable Long providerId) {
        log.info("GET request for rating statistics of provider ID: {}", providerId);
        return ResponseEntity.ok(reviewService.getAverageRating(providerId));
    }
}
