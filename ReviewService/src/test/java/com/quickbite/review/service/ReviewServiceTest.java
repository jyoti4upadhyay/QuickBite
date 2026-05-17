package com.quickbite.review.service;

import com.quickbite.review.dto.request.CreateReviewRequest;
import com.quickbite.review.dto.request.UpdateReviewRequest;
import com.quickbite.review.dto.response.ReviewResponse;
import com.quickbite.review.entity.Review;
import com.quickbite.review.event.RatingEventPublisher;
import com.quickbite.review.mapper.ReviewMapper;
import com.quickbite.review.repository.ReviewRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private ReviewMapper reviewMapper;

    @Mock
    private RatingEventPublisher ratingEventPublisher;

    @InjectMocks
    private ReviewServiceImpl reviewService;

    @Test
    void addReview_ShouldAddReviewSuccessfully() {

        CreateReviewRequest request = CreateReviewRequest.builder()
                .orderId(1001L)
                .customerId(1L)
                .restaurantId(101L)
                .agentId(201L)
                .foodRating(5)
                .deliveryRating(4)
                .comment("Very good food")
                .build();

        Review review = Review.builder()
                .orderId(1001L)
                .customerId(1L)
                .restaurantId(101L)
                .agentId(201L)
                .foodRating(5)
                .deliveryRating(4)
                .comment("Very good food")
                .isActive(true)
                .isVerified(true)
                .isFlagged(false)
                .build();

        Review savedReview = Review.builder()
                .reviewId(1L)
                .orderId(1001L)
                .customerId(1L)
                .restaurantId(101L)
                .agentId(201L)
                .foodRating(5)
                .deliveryRating(4)
                .comment("Very good food")
                .isActive(true)
                .isVerified(true)
                .isFlagged(false)
                .build();

        ReviewResponse response = ReviewResponse.builder()
                .reviewId(1L)
                .orderId(1001L)
                .customerId(1L)
                .restaurantId(101L)
                .agentId(201L)
                .foodRating(5)
                .deliveryRating(4)
                .comment("Very good food")
                .isActive(true)
                .isVerified(true)
                .isFlagged(false)
                .build();

        when(reviewRepository.existsByOrderId(1001L))
                .thenReturn(false);

        when(reviewMapper.toReview(request))
                .thenReturn(review);

        when(reviewRepository.save(review))
                .thenReturn(savedReview);

        when(reviewRepository.avgFoodRatingByRestaurantId(101L))
                .thenReturn(5.0);

        when(reviewRepository.countByRestaurantIdAndIsActiveTrue(101L))
                .thenReturn(1L);

        when(reviewRepository.avgDeliveryRatingByAgentId(201L))
                .thenReturn(4.0);

        when(reviewRepository.countByAgentIdAndIsActiveTrue(201L))
                .thenReturn(1L);

        doNothing().when(ratingEventPublisher)
                .publishRestaurantRatingUpdate(101L, 5.0, 1L);

        doNothing().when(ratingEventPublisher)
                .publishAgentRatingUpdate(201L, 4.0, 1L);

        when(reviewMapper.toReviewResponse(savedReview))
                .thenReturn(response);

        ReviewResponse result = reviewService.addReview(request);

        assertNotNull(result);
        assertEquals(1L, result.getReviewId());
        assertEquals(5, result.getFoodRating());
        assertEquals(4, result.getDeliveryRating());
        assertEquals("Very good food", result.getComment());

        verify(reviewRepository, times(1)).save(review);
        verify(ratingEventPublisher, times(1))
                .publishRestaurantRatingUpdate(101L, 5.0, 1L);
        verify(ratingEventPublisher, times(1))
                .publishAgentRatingUpdate(201L, 4.0, 1L);
    }

    @Test
    void getReviewById_ShouldReturnReview_WhenReviewExists() {

        Review review = Review.builder()
                .reviewId(1L)
                .orderId(1001L)
                .customerId(1L)
                .restaurantId(101L)
                .foodRating(5)
                .comment("Nice")
                .isActive(true)
                .build();

        ReviewResponse response = ReviewResponse.builder()
                .reviewId(1L)
                .orderId(1001L)
                .customerId(1L)
                .restaurantId(101L)
                .foodRating(5)
                .comment("Nice")
                .isActive(true)
                .build();

        when(reviewRepository.findById(1L))
                .thenReturn(Optional.of(review));

        when(reviewMapper.toReviewResponse(review))
                .thenReturn(response);

        ReviewResponse result = reviewService.getReviewById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getReviewId());
        assertEquals(5, result.getFoodRating());
    }

    @Test
    void updateReview_ShouldUpdateReviewSuccessfully() {

        UpdateReviewRequest request = UpdateReviewRequest.builder()
                .foodRating(4)
                .deliveryRating(5)
                .comment("Updated review")
                .build();

        Review review = Review.builder()
                .reviewId(1L)
                .orderId(1001L)
                .customerId(1L)
                .restaurantId(101L)
                .agentId(201L)
                .foodRating(3)
                .deliveryRating(3)
                .comment("Old review")
                .isActive(true)
                .build();

        Review savedReview = Review.builder()
                .reviewId(1L)
                .orderId(1001L)
                .customerId(1L)
                .restaurantId(101L)
                .agentId(201L)
                .foodRating(4)
                .deliveryRating(5)
                .comment("Updated review")
                .isActive(true)
                .build();

        ReviewResponse response = ReviewResponse.builder()
                .reviewId(1L)
                .orderId(1001L)
                .customerId(1L)
                .restaurantId(101L)
                .agentId(201L)
                .foodRating(4)
                .deliveryRating(5)
                .comment("Updated review")
                .isActive(true)
                .build();

        when(reviewRepository.findById(1L))
                .thenReturn(Optional.of(review));

        when(reviewRepository.save(review))
                .thenReturn(savedReview);

        when(reviewRepository.avgFoodRatingByRestaurantId(101L))
                .thenReturn(4.0);

        when(reviewRepository.countByRestaurantIdAndIsActiveTrue(101L))
                .thenReturn(1L);

        when(reviewRepository.avgDeliveryRatingByAgentId(201L))
                .thenReturn(5.0);

        when(reviewRepository.countByAgentIdAndIsActiveTrue(201L))
                .thenReturn(1L);

        doNothing().when(ratingEventPublisher)
                .publishRestaurantRatingUpdate(101L, 4.0, 1L);

        doNothing().when(ratingEventPublisher)
                .publishAgentRatingUpdate(201L, 5.0, 1L);

        when(reviewMapper.toReviewResponse(savedReview))
                .thenReturn(response);

        ReviewResponse result = reviewService.updateReview(1L, request);

        assertNotNull(result);
        assertEquals(4, result.getFoodRating());
        assertEquals(5, result.getDeliveryRating());
        assertEquals("Updated review", result.getComment());

        verify(reviewRepository, times(1)).save(review);
    }

    @Test
    void deleteReview_ShouldSoftDeleteReviewSuccessfully() {

        Review review = Review.builder()
                .reviewId(1L)
                .orderId(1001L)
                .customerId(1L)
                .restaurantId(101L)
                .agentId(201L)
                .foodRating(5)
                .deliveryRating(4)
                .comment("Nice")
                .isActive(true)
                .build();

        when(reviewRepository.findById(1L))
                .thenReturn(Optional.of(review));

        when(reviewRepository.save(review))
                .thenReturn(review);

        when(reviewRepository.avgFoodRatingByRestaurantId(101L))
                .thenReturn(0.0);

        when(reviewRepository.countByRestaurantIdAndIsActiveTrue(101L))
                .thenReturn(0L);

        when(reviewRepository.avgDeliveryRatingByAgentId(201L))
                .thenReturn(0.0);

        when(reviewRepository.countByAgentIdAndIsActiveTrue(201L))
                .thenReturn(0L);

        doNothing().when(ratingEventPublisher)
                .publishRestaurantRatingUpdate(101L, 0.0, 0L);

        doNothing().when(ratingEventPublisher)
                .publishAgentRatingUpdate(201L, 0.0, 0L);

        reviewService.deleteReview(1L);

        assertFalse(review.getIsActive());

        verify(reviewRepository, times(1)).save(review);
    }

    @Test
    void getReviewsByRestaurant_ShouldReturnReviews() {

        Review review = Review.builder()
                .reviewId(1L)
                .restaurantId(101L)
                .foodRating(5)
                .isActive(true)
                .build();

        ReviewResponse response = ReviewResponse.builder()
                .reviewId(1L)
                .restaurantId(101L)
                .foodRating(5)
                .isActive(true)
                .build();

        when(reviewRepository.findByRestaurantIdAndIsActiveTrueOrderByCreatedAtDesc(101L))
                .thenReturn(List.of(review));

        when(reviewMapper.toReviewResponseList(List.of(review)))
                .thenReturn(List.of(response));

        List<ReviewResponse> result = reviewService.getReviewsByRestaurant(101L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(5, result.get(0).getFoodRating());
    }

    @Test
    void getReviewsByCustomer_ShouldReturnReviews() {

        Review review = Review.builder()
                .reviewId(1L)
                .customerId(1L)
                .foodRating(4)
                .isActive(true)
                .build();

        ReviewResponse response = ReviewResponse.builder()
                .reviewId(1L)
                .customerId(1L)
                .foodRating(4)
                .isActive(true)
                .build();

        when(reviewRepository.findByCustomerIdAndIsActiveTrueOrderByCreatedAtDesc(1L))
                .thenReturn(List.of(review));

        when(reviewMapper.toReviewResponseList(List.of(review)))
                .thenReturn(List.of(response));

        List<ReviewResponse> result = reviewService.getReviewsByCustomer(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(4, result.get(0).getFoodRating());
    }
}