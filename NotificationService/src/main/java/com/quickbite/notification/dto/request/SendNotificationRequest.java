package com.quickbite.notification.dto.request;

import com.quickbite.notification.entity.NotificationChannel;
import com.quickbite.notification.entity.NotificationType;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;

/**
 * Request to send a single notification to one recipient via one channel.
 * Used by REST API (admin or internal service-to-service calls).
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SendNotificationRequest {

    @NotNull(message = "Recipient ID is required")
    private Long recipientId;

    @NotNull(message = "Notification type is required")
    private NotificationType type;

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must be at most 200 characters")
    private String title;

    @NotBlank(message = "Message is required")
    @Size(max = 1000, message = "Message must be at most 1000 characters")
    private String message;

    @NotNull(message = "Channel is required")
    private NotificationChannel channel;

    private Long relatedId;
    private String relatedType;
    private String deepLinkUrl;

    // ── Optional email/SMS contact (used when no user lookup is needed) ────
    private String recipientEmail;
    private String recipientPhone;
}