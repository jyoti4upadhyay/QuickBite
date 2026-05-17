package com.quickbite.review.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Core Review aggregate.
 *
 * Business rules enforced here:
 *  - ONE review per order (unique constraint on orderId)
 *  - Dual ratings: foodRating (restaurant) + deliveryRating (agent)
 *  - isVerified = true means admin has approved the review (visible by default)
 *  - isFlagged  = true means owner flagged it for moderation
 *  - isActive   = false means admin removed it (soft delete)
 */
@Entity
@Table(
        name = "reviews",
        uniqueConstraints = {
                @UniqueConstraint(name = "uq_review_order", columnNames = "orderId")
        },
        indexes = {
                @Index(name = "idx_review_restaurant", columnList = "restaurantId"),
                @Index(name = "idx_review_customer",   columnList = "customerId"),
                @Index(name = "idx_review_agent",      columnList = "agentId"),
                @Index(name = "idx_review_order",      columnList = "orderId"),
                @Index(name = "idx_review_active",     columnList = "isActive"),
                @Index(name = "idx_review_flagged",    columnList = "isFlagged")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reviewId;

    /** Unique — enforces one-review-per-order */
    @Column(nullable = false, unique = true)
    private Long orderId;

    @Column(nullable = false)
    private Long customerId;

    @Column(nullable = false)
    private Long restaurantId;

    /** May be null if order had no delivery agent (e.g., self-pickup — future feature) */
    private Long agentId;

    // ── Dual Ratings ─────────────────────────────────────────────────

    /** Food quality rating — 1 to 5 stars */
    @Column(nullable = false)
    private Integer foodRating;

    /**
     * Delivery experience rating — 1 to 5 stars.
     * Nullable if no delivery agent was assigned.
     */
    private Integer deliveryRating;

    /** Free-text review body */
    @Column(columnDefinition = "TEXT")
    private String comment;

    // ── Moderation state ─────────────────────────────────────────────

    /** Admin-verified reviews are shown by default */
    @Column(nullable = false)
    @Builder.Default
    private Boolean isVerified = true;

    /** Restaurant owner flagged this review for admin moderation */
    @Column(nullable = false)
    @Builder.Default
    private Boolean isFlagged = false;

    /** Reason provided when flagging */
    @Column(length = 255)
    private String flagReason;

    /** Soft delete — admin removed the review */
    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    /** Admin note when removing */
    @Column(length = 255)
    private String moderationNote;

    // ── Timestamps ────────────────────────────────────────────────────

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}