package com.hyperlocal.reviews.service;

import com.hyperlocal.reviews.model.Review;
import java.util.List;
import java.util.Map;

public interface ReviewService {
    Review createReview(Review review);
    List<Review> getProviderReviews(Long providerId);
    Map<String, Object> getAverageRating(Long providerId);
}
