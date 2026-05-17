package com.quickbite.review.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateReviewRequest {

    @Min(value = 1, message = "Food rating must be at least 1")
    @Max(value = 5, message = "Food rating must not exceed 5")
    private Integer foodRating;

    @Min(value = 1, message = "Delivery rating must be at least 1")
    @Max(value = 5, message = "Delivery rating must not exceed 5")
    private Integer deliveryRating;

    @Size(max = 1000, message = "Comment must not exceed 1000 characters")
    private String comment;
}