package com.quickbite.review.controller;

import com.quickbite.review.dto.request.CreateReviewRequest;
import com.quickbite.review.dto.request.FlagReviewRequest;
import com.quickbite.review.dto.request.ModerateReviewRequest;
import com.quickbite.review.dto.request.UpdateReviewRequest;
import com.quickbite.review.dto.response.ApiResponse;
import com.quickbite.review.dto.response.RatingStatsResponse;
import com.quickbite.review.dto.response.ReviewResponse;
import com.quickbite.review.service.ReviewService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reviews")
@RequiredArgsConstructor
@Slf4j
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<ReviewResponse>> addReview(
            @Valid @RequestBody CreateReviewRequest request,
            HttpServletRequest servletRequest) {

        request.setCustomerId(getUserId(servletRequest));

        ReviewResponse response = reviewService.addReview(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Review submitted successfully!", response));
    }

    @GetMapping("/{reviewId}")
    public ResponseEntity<ApiResponse<ReviewResponse>> getReviewById(@PathVariable Long reviewId) {
        return ResponseEntity.ok(ApiResponse.success(reviewService.getReviewById(reviewId)));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<ReviewResponse>> getReviewByOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(ApiResponse.success(reviewService.getReviewByOrderId(orderId)));
    }

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<ApiResponse<List<ReviewResponse>>> getReviewsByRestaurant(
            @PathVariable Long restaurantId) {

        return ResponseEntity.ok(ApiResponse.success(
                reviewService.getReviewsByRestaurant(restaurantId)
        ));
    }

    @GetMapping("/agent/{agentId}")
    public ResponseEntity<ApiResponse<List<ReviewResponse>>> getReviewsByAgent(
            @PathVariable Long agentId) {

        return ResponseEntity.ok(ApiResponse.success(reviewService.getReviewsByAgent(agentId)));
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('CUSTOMER') and #customerId == authentication.principal)")
    public ResponseEntity<ApiResponse<List<ReviewResponse>>> getReviewsByCustomer(
            @PathVariable Long customerId) {

        return ResponseEntity.ok(ApiResponse.success(
                reviewService.getReviewsByCustomer(customerId)
        ));
    }

    @GetMapping("/stats/restaurant/{restaurantId}")
    public ResponseEntity<ApiResponse<RatingStatsResponse>> getRestaurantStats(
            @PathVariable Long restaurantId) {

        return ResponseEntity.ok(ApiResponse.success(
                reviewService.getRestaurantRatingStats(restaurantId)
        ));
    }

    @GetMapping("/stats/agent/{agentId}")
    public ResponseEntity<ApiResponse<RatingStatsResponse>> getAgentStats(
            @PathVariable Long agentId) {

        return ResponseEntity.ok(ApiResponse.success(
                reviewService.getAgentRatingStats(agentId)
        ));
    }

    @PutMapping("/{reviewId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<ApiResponse<ReviewResponse>> updateReview(
            @PathVariable Long reviewId,
            @Valid @RequestBody UpdateReviewRequest request) {

        return ResponseEntity.ok(ApiResponse.success(
                "Review updated",
                reviewService.updateReview(reviewId, request)
        ));
    }

    @DeleteMapping("/{reviewId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteReview(@PathVariable Long reviewId) {
        reviewService.deleteReview(reviewId);
        return ResponseEntity.ok(ApiResponse.success("Review deleted", null));
    }

    @PatchMapping("/{reviewId}/flag")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<ReviewResponse>> flagReview(
            @PathVariable Long reviewId,
            @Valid @RequestBody FlagReviewRequest request) {

        return ResponseEntity.ok(ApiResponse.success(
                "Review flagged for moderation",
                reviewService.flagReview(reviewId, request)
        ));
    }

    @PatchMapping("/{reviewId}/moderate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ReviewResponse>> moderateReview(
            @PathVariable Long reviewId,
            @Valid @RequestBody ModerateReviewRequest request) {

        return ResponseEntity.ok(ApiResponse.success(
                "Review moderation action applied",
                reviewService.moderateReview(reviewId, request)
        ));
    }

    @GetMapping("/flagged")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<ReviewResponse>>> getFlaggedReviews() {
        return ResponseEntity.ok(ApiResponse.success(
                "Flagged reviews pending moderation",
                reviewService.getFlaggedReviews()
        ));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<ReviewResponse>>> getAllReviews() {
        return ResponseEntity.ok(ApiResponse.success(reviewService.getAllReviews()));
    }

    private Long getUserId(HttpServletRequest request) {
        Object userId = request.getAttribute("userId");

        if (userId == null) {
            throw new IllegalStateException("User ID missing from JWT token");
        }

        if (userId instanceof Long id) return id;
        if (userId instanceof Integer id) return id.longValue();

        return Long.valueOf(userId.toString());
    }
}