package com.quickbite.notification.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;

/**
 * Admin-level broadcast: send a notification to a list of users (or all users).
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BroadcastRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 200)
    private String title;

    @NotBlank(message = "Message is required")
    @Size(max = 1000)
    private String message;

    /**
     * If empty → broadcast to ALL users (fetched from auth-service).
     * If non-empty → send only to these specific recipient IDs.
     */
    private List<Long> recipientIds;

    private String deepLinkUrl;
}