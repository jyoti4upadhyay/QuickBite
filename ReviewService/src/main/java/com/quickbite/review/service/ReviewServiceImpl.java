package com.quickbite.review.service;

import com.quickbite.review.dto.request.CreateReviewRequest;
import com.quickbite.review.dto.request.FlagReviewRequest;
import com.quickbite.review.dto.request.ModerateReviewRequest;
import com.quickbite.review.dto.request.UpdateReviewRequest;
import com.quickbite.review.dto.response.RatingStatsResponse;
import com.quickbite.review.dto.response.ReviewResponse;
import com.quickbite.review.entity.Review;
import com.quickbite.review.event.RatingEventPublisher;
import com.quickbite.review.exception.DuplicateReviewException;
import com.quickbite.review.exception.ResourceNotFoundException;
import com.quickbite.review.exception.ReviewException;
import com.quickbite.review.mapper.ReviewMapper;
import com.quickbite.review.repository.ReviewRepository;
import com.quickbite.review.service.ReviewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReviewMapper reviewMapper;
    private final RatingEventPublisher ratingEventPublisher;

    // ═══════════════════════════════════════════════════════════════════
    //  ADD REVIEW
    // ═══════════════════════════════════════════════════════════════════

    @Override
    public ReviewResponse addReview(CreateReviewRequest request) {
        log.info("Adding review for orderId={} by customerId={}",
                request.getOrderId(), request.getCustomerId());

        // ── Business rule: exactly ONE review per order ───────────────
        if (reviewRepository.existsByOrderId(request.getOrderId())) {
            throw new DuplicateReviewException(
                    "A review has already been submitted for order: " + request.getOrderId());
        }

        // ── Validate delivery rating provided if agent is present ─────
        if (request.getAgentId() != null && request.getDeliveryRating() == null) {
            throw new ReviewException(
                    "Delivery rating is required when a delivery agent is assigned");
        }

        Review review = reviewMapper.toReview(request);
        Review saved  = reviewRepository.save(review);
        log.info("Review {} created for orderId={}", saved.getReviewId(), request.getOrderId());

        // ── Propagate updated averages to restaurant & delivery services ──
        propagateRatings(saved);

        return reviewMapper.toReviewResponse(saved);
    }

    // ═══════════════════════════════════════════════════════════════════
    //  READ
    // ═══════════════════════════════════════════════════════════════════

    @Override
    @Transactional(readOnly = true)
    public ReviewResponse getReviewById(Long reviewId) {
        return reviewMapper.toReviewResponse(findActiveReview(reviewId));
    }

    @Override
    @Transactional(readOnly = true)
    public ReviewResponse getReviewByOrderId(Long orderId) {
        Review review = reviewRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No review found for orderId: " + orderId));
        return reviewMapper.toReviewResponse(review);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewResponse> getReviewsByRestaurant(Long restaurantId) {
        return reviewMapper.toReviewResponseList(
                reviewRepository.findByRestaurantIdAndIsActiveTrueOrderByCreatedAtDesc(restaurantId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewResponse> getReviewsByAgent(Long agentId) {
        return reviewMapper.toReviewResponseList(
                reviewRepository.findByAgentIdAndIsActiveTrueOrderByCreatedAtDesc(agentId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewResponse> getReviewsByCustomer(Long customerId) {
        return reviewMapper.toReviewResponseList(
                reviewRepository.findByCustomerIdAndIsActiveTrueOrderByCreatedAtDesc(customerId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewResponse> getAllReviews() {
        return reviewMapper.toReviewResponseList(reviewRepository.findAll());
    }

    // ═══════════════════════════════════════════════════════════════════
    //  UPDATE REVIEW
    // ═══════════════════════════════════════════════════════════════════

    @Override
    public ReviewResponse updateReview(Long reviewId, UpdateReviewRequest request) {
        log.info("Updating review {}", reviewId);
        Review review = findActiveReview(reviewId);

        if (request.getFoodRating()     != null) review.setFoodRating(request.getFoodRating());
        if (request.getDeliveryRating() != null) review.setDeliveryRating(request.getDeliveryRating());
        if (request.getComment()        != null) review.setComment(request.getComment());

        Review saved = reviewRepository.save(review);

        // Re-propagate updated averages
        propagateRatings(saved);

        return reviewMapper.toReviewResponse(saved);
    }

    // ═══════════════════════════════════════════════════════════════════
    //  SOFT DELETE
    // ═══════════════════════════════════════════════════════════════════

    @Override
    public void deleteReview(Long reviewId) {
        log.info("Soft-deleting review {}", reviewId);
        Review review = findActiveReview(reviewId);
        review.setIsActive(false);
        reviewRepository.save(review);

        // Re-propagate averages now that this review is excluded
        propagateRatings(review);
    }

    // ═══════════════════════════════════════════════════════════════════
    //  RATING STATS
    // ═══════════════════════════════════════════════════════════════════

    @Override
    @Transactional(readOnly = true)
    public RatingStatsResponse getRestaurantRatingStats(Long restaurantId) {
        Double avg   = reviewRepository.avgFoodRatingByRestaurantId(restaurantId);
        long   count = reviewRepository.countByRestaurantIdAndIsActiveTrue(restaurantId);
        return RatingStatsResponse.builder()
                .entityId(restaurantId)
                .entityType("RESTAURANT")
                .averageRating(avg != null ? Math.round(avg * 100.0) / 100.0 : 0.0)
                .totalReviews(count)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public RatingStatsResponse getAgentRatingStats(Long agentId) {
        Double avg   = reviewRepository.avgDeliveryRatingByAgentId(agentId);
        long   count = reviewRepository.countByAgentIdAndIsActiveTrue(agentId);
        return RatingStatsResponse.builder()
                .entityId(agentId)
                .entityType("AGENT")
                .averageRating(avg != null ? Math.round(avg * 100.0) / 100.0 : 0.0)
                .totalReviews(count)
                .build();
    }

    // ═══════════════════════════════════════════════════════════════════
    //  MODERATION
    // ═══════════════════════════════════════════════════════════════════

    @Override
    public ReviewResponse flagReview(Long reviewId, FlagReviewRequest request) {
        log.info("Flagging review {} — reason: {}", reviewId, request.getReason());
        Review review = findActiveReview(reviewId);

        if (review.getIsFlagged()) {
            throw new ReviewException("Review " + reviewId + " is already flagged");
        }

        review.setIsFlagged(true);
        review.setFlagReason(request.getReason());
        return reviewMapper.toReviewResponse(reviewRepository.save(review));
    }

    @Override
    public ReviewResponse moderateReview(Long reviewId, ModerateReviewRequest request) {
        log.info("Moderating review {} — action: {}", reviewId, request.getAction());
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Review not found with ID: " + reviewId));

        switch (request.getAction()) {
            case APPROVE -> {
                // Clear the flag — review stays visible
                review.setIsFlagged(false);
                review.setFlagReason(null);
                review.setIsVerified(true);
                review.setModerationNote(request.getNote());
                log.info("Review {} approved by admin", reviewId);
            }
            case REMOVE -> {
                // Soft delete with moderation note
                review.setIsActive(false);
                review.setModerationNote(request.getNote());
                log.info("Review {} removed by admin", reviewId);

                // Re-propagate averages without this review
                reviewRepository.save(review);
                propagateRatings(review);
            }
        }

        return reviewMapper.toReviewResponse(reviewRepository.save(review));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewResponse> getFlaggedReviews() {
        return reviewMapper.toReviewResponseList(
                reviewRepository.findByIsFlaggedTrueAndIsActiveTrueOrderByCreatedAtAsc());
    }

    // ═══════════════════════════════════════════════════════════════════
    //  Private helpers
    // ═══════════════════════════════════════════════════════════════════

    private Review findActiveReview(Long reviewId) {
        return reviewRepository.findById(reviewId)
                .filter(Review::getIsActive)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Review not found with ID: " + reviewId));
    }

    /**
     * After any review mutation (create/update/delete/moderate),
     * recompute averages and publish to RabbitMQ so restaurant-service
     * and delivery-service can update their avgRating fields.
     */
    private void propagateRatings(Review review) {
        // 1. Restaurant food rating
        try {
            Double restaurantAvg =
                    reviewRepository.avgFoodRatingByRestaurantId(review.getRestaurantId());
            long restaurantCount =
                    reviewRepository.countByRestaurantIdAndIsActiveTrue(review.getRestaurantId());

            double roundedAvg = restaurantAvg != null
                    ? Math.round(restaurantAvg * 100.0) / 100.0 : 0.0;
            ratingEventPublisher.publishRestaurantRatingUpdate(
                    review.getRestaurantId(), roundedAvg, restaurantCount);
        } catch (Exception e) {
            log.error("Failed to propagate restaurant rating: {}", e.getMessage());
        }

        // 2. Delivery agent rating (only if agent was assigned)
        if (review.getAgentId() != null) {
            try {
                Double agentAvg =
                        reviewRepository.avgDeliveryRatingByAgentId(review.getAgentId());
                long agentCount =
                        reviewRepository.countByAgentIdAndIsActiveTrue(review.getAgentId());

                double roundedAvg = agentAvg != null
                        ? Math.round(agentAvg * 100.0) / 100.0 : 0.0;
                ratingEventPublisher.publishAgentRatingUpdate(
                        review.getAgentId(), roundedAvg, agentCount);
            } catch (Exception e) {
                log.error("Failed to propagate agent rating: {}", e.getMessage());
            }
        }
    }
}