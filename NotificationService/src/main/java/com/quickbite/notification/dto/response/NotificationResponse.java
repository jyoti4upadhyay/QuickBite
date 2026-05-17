package com.quickbite.notification.dto.response;

import com.quickbite.notification.entity.NotificationChannel;
import com.quickbite.notification.entity.NotificationType;
import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class NotificationResponse {

    private Long notificationId;
    private Long recipientId;
    private NotificationType type;
    private String title;
    private String message;
    private NotificationChannel channel;
    private Long relatedId;
    private String relatedType;
    private String deepLinkUrl;
    private Boolean isRead;
    private LocalDateTime readAt;
    private LocalDateTime sentAt;
    private Boolean isDelivered;
    private String failureReason;
}