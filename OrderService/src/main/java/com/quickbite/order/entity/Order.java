package com.quickbite.order.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Core Order aggregate root.
 * OrderItems are an immutable snapshot of the cart at checkout time.
 */
@Entity
@Table(name = "orders", indexes = {
        @Index(name = "idx_order_customer", columnList = "customerId"),
        @Index(name = "idx_order_restaurant", columnList = "restaurantId"),
        @Index(name = "idx_order_agent", columnList = "deliveryAgentId"),
        @Index(name = "idx_order_status", columnList = "orderStatus"),
        @Index(name = "idx_order_date", columnList = "orderDate")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "orderItems")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderId;

    @Column(nullable = false)
    private Long customerId;

    @Column(nullable = false)
    private Long restaurantId;

    /** Assigned after order is confirmed — may be null initially */
    private Long deliveryAgentId;

    // ── Financials ────────────────────────────────────────────────────

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subTotal;

    @Column(nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal finalAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentMode paymentMode;

    /** Set once payment is processed — null for COD until delivery */
    @Column(length = 100)
    private String paymentTransactionId;

    // ── Status ────────────────────────────────────────────────────────

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private OrderStatus orderStatus = OrderStatus.PLACED;

    // ── Delivery info ─────────────────────────────────────────────────

    @Column(nullable = false, length = 500)
    private String deliveryAddress;

    @Column(length = 255)
    private String specialInstructions;

    /** Estimated delivery time in minutes (set by restaurant) */
    private Integer estimatedDeliveryMinutes;

    /** Promo code used at cart level, stored for reference */
    @Column(length = 50)
    private String promoCode;

    // ── Timestamps ────────────────────────────────────────────────────

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime orderDate;

    /** Restaurant confirmed order */
    private LocalDateTime confirmedAt;

    /** Kitchen started preparing */
    private LocalDateTime preparingAt;

    /** Restaurant marked ready for pickup */
    private LocalDateTime readyForPickupAt;

    /** Delivery agent picked order */
    private LocalDateTime pickedUpAt;

    /** Delivery agent started delivery */
    private LocalDateTime onTheWayAt;

    /** Order successfully delivered */
    private LocalDateTime deliveredAt;

    /** Order cancelled */
    private LocalDateTime cancelledAt;

    private String cancellationReason;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // ── Items ─────────────────────────────────────────────────────────

    @OneToMany(
            mappedBy = "order",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    @Builder.Default
    private List<OrderItem> orderItems = new ArrayList<>();

    // ── Domain logic ──────────────────────────────────────────────────

    public void transitionTo(OrderStatus newStatus) {

        if (!this.orderStatus.canTransitionTo(newStatus)) {

            throw new IllegalStateException(
                    "Cannot transition order " + orderId +
                            " from " + orderStatus +
                            " to " + newStatus
            );
        }

        this.orderStatus = newStatus;

        LocalDateTime now = LocalDateTime.now();

        switch (newStatus) {

            case CONFIRMED ->
                    this.confirmedAt = now;

            case PREPARING ->
                    this.preparingAt = now;

            case READY_FOR_PICKUP ->
                    this.readyForPickupAt = now;

            case PICKED_UP ->
                    this.pickedUpAt = now;

            case ON_THE_WAY ->
                    this.onTheWayAt = now;

            case DELIVERED ->
                    this.deliveredAt = now;

            case CANCELLED ->
                    this.cancelledAt = now;

            default -> {
            }
        }
    }

    public boolean isCancellable() {

        return orderStatus == OrderStatus.PLACED
                || orderStatus == OrderStatus.CONFIRMED;
    }
}