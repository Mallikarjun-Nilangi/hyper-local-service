package com.hyperlocal.reviews.service;

import com.hyperlocal.reviews.model.Review;
import com.hyperlocal.reviews.repository.ReviewRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReviewServiceImpl implements ReviewService {

    private static final Logger log = LoggerFactory.getLogger(ReviewServiceImpl.class);

    @Autowired
    private ReviewRepository reviewRepository;

    @Override
    @Transactional
    public Review createReview(Review review) {
        log.info("Request to create review for booking ID: {} and provider ID: {}", review.getBookingId(), review.getProviderId());
        try {
            List<Review> providerReviews = reviewRepository.findByProviderId(review.getProviderId());
            boolean exists = providerReviews.stream().anyMatch(r -> r.getBookingId().equals(review.getBookingId()));
            if (exists) {
                log.warn("Review already submitted for booking ID: {}", review.getBookingId());
                throw new IllegalArgumentException("Review already submitted for this booking!");
            }

            Review saved = reviewRepository.save(review);
            log.info("Review saved successfully. ID: {}", saved.getId());
            return saved;
        } catch (Exception e) {
            log.error("Failed to create review: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Override
    public List<Review> getProviderReviews(Long providerId) {
        log.info("Request to get reviews for provider ID: {}", providerId);
        return reviewRepository.findByProviderId(providerId);
    }

    @Override
    public Map<String, Object> getAverageRating(Long providerId) {
        log.info("Request to calculate average rating for provider ID: {}", providerId);
        List<Review> reviews = reviewRepository.findByProviderId(providerId);
        
        double avg = 5.0;
        int total = reviews.size();
        
        if (total > 0) {
            double sum = reviews.stream().mapToInt(Review::getRating).sum();
            avg = sum / total;
        }

        avg = Math.round(avg * 10.0) / 10.0;

        Map<String, Object> result = new HashMap<>();
        result.put("providerId", providerId);
        result.put("averageRating", avg);
        result.put("totalReviews", total);

        log.info("Calculated average: {} based on {} reviews.", avg, total);
        return result;
    }
}
