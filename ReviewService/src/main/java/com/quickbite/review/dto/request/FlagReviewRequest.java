package com.quickbite.review.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FlagReviewRequest {

    @NotBlank(message = "Flag reason is required")
    @Size(max = 255, message = "Reason must not exceed 255 characters")
    private String reason;
}