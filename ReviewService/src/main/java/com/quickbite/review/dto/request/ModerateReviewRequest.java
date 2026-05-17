package com.quickbite.review.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ModerateReviewRequest {

    @NotNull(message = "Action is required: APPROVE or REMOVE")
    private ModerationAction action;

    @Size(max = 255, message = "Note must not exceed 255 characters")
    private String note;

    public enum ModerationAction {
        APPROVE,  // Clear flag, keep review visible
        REMOVE    // Soft-delete the review
    }
}