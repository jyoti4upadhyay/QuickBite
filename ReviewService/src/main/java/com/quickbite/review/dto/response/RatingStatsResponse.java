package com.quickbite.review.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RatingStatsResponse {

    private Long entityId;           // restaurantId or agentId
    private String entityType;       // "RESTAURANT" or "AGENT"
    private Double averageRating;
    private Long totalReviews;
}