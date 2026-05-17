package com.quickbite.review.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewResponse {

    private Long reviewId;
    private Long orderId;
    private Long customerId;
    private Long restaurantId;
    private Long agentId;

    private Integer foodRating;
    private Integer deliveryRating;
    private String comment;

    private Boolean isVerified;
    private Boolean isFlagged;
    private Boolean isActive;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}