package com.quickbite.review.service;

import com.quickbite.review.dto.request.CreateReviewRequest;
import com.quickbite.review.dto.request.FlagReviewRequest;
import com.quickbite.review.dto.request.ModerateReviewRequest;
import com.quickbite.review.dto.request.UpdateReviewRequest;
import com.quickbite.review.dto.response.RatingStatsResponse;
import com.quickbite.review.dto.response.ReviewResponse;

import java.util.List;

public interface ReviewService {

    // ── CRUD ──────────────────────────────────────────────────────────────────
    ReviewResponse addReview(CreateReviewRequest request);
    ReviewResponse getReviewById(Long reviewId);
    ReviewResponse getReviewByOrderId(Long orderId);
    ReviewResponse updateReview(Long reviewId, UpdateReviewRequest request);
    void deleteReview(Long reviewId);   // soft delete

    // ── By entity ─────────────────────────────────────────────────────────────
    List<ReviewResponse> getReviewsByRestaurant(Long restaurantId);
    List<ReviewResponse> getReviewsByAgent(Long agentId);
    List<ReviewResponse> getReviewsByCustomer(Long customerId);

    // ── Rating stats ──────────────────────────────────────────────────────────
    RatingStatsResponse getRestaurantRatingStats(Long restaurantId);
    RatingStatsResponse getAgentRatingStats(Long agentId);

    // ── Moderation ────────────────────────────────────────────────────────────
    ReviewResponse flagReview(Long reviewId, FlagReviewRequest request);
    ReviewResponse moderateReview(Long reviewId, ModerateReviewRequest request);
    List<ReviewResponse> getFlaggedReviews();

    // ── Admin ─────────────────────────────────────────────────────────────────
    List<ReviewResponse> getAllReviews();
}