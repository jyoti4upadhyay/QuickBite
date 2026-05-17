package com.quickbite.review.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateReviewRequest {

    @NotNull(message = "Order ID is required")
    private Long orderId;

    @NotNull(message = "Customer ID is required")
    private Long customerId;

    @NotNull(message = "Restaurant ID is required")
    private Long restaurantId;

    /** Nullable — may be null if order had no assigned agent */
    private Long agentId;

    @NotNull(message = "Food rating is required")
    @Min(value = 1, message = "Food rating must be at least 1")
    @Max(value = 5, message = "Food rating must not exceed 5")
    private Integer foodRating;

    @Min(value = 1, message = "Delivery rating must be at least 1")
    @Max(value = 5, message = "Delivery rating must not exceed 5")
    private Integer deliveryRating;

    @Size(max = 1000, message = "Comment must not exceed 1000 characters")
    private String comment;
}