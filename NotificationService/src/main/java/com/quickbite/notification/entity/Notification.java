package com.quickbite.notification.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Persisted notification record.
 *
 * One row per notification sent to one recipient.
 * Supports in-app read/unread state tracking and badge count.
 */
@Entity
@Table(
        name = "notifications",
        indexes = {
                @Index(name = "idx_recipient_id",       columnList = "recipient_id"),
                @Index(name = "idx_recipient_is_read",  columnList = "recipient_id, is_read"),
                @Index(name = "idx_related_id",         columnList = "related_id"),
                @Index(name = "idx_type",               columnList = "type"),
                @Index(name = "idx_sent_at",            columnList = "sent_at")
        }
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long notificationId;

    /** The user ID who receives this notification */
    @Column(name = "recipient_id", nullable = false)
    private Long recipientId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private NotificationType type;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 1000)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private NotificationChannel channel;

    /** The orderId, paymentId, reviewId etc. this notification is about */
    @Column(name = "related_id")
    private Long relatedId;

    /** e.g. "ORDER", "PAYMENT", "REVIEW" */
    @Column(name = "related_type", length = 30)
    private String relatedType;

    /** Deep link for mobile / web navigation */
    @Column(name = "deep_link_url", length = 500)
    private String deepLinkUrl;

    /** Only relevant for APP channel — tracks read/unread state */
    @Column(name = "is_read", nullable = false)
    @Builder.Default
    private Boolean isRead = false;

    @Column(name = "read_at")
    private LocalDateTime readAt;

    @CreationTimestamp
    @Column(name = "sent_at", updatable = false)
    private LocalDateTime sentAt;

    /** Whether the underlying channel delivery succeeded */
    @Column(name = "is_delivered", nullable = false)
    @Builder.Default
    private Boolean isDelivered = false;

    @Column(name = "failure_reason", length = 500)
    private String failureReason;
}