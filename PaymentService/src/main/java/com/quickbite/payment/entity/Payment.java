package com.quickbite.payment.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * One Payment record per Order.
 * For wallet payments the walletTransactionId links to a WalletStatement.
 * For external payments (card/UPI) the gatewayTransactionId is the
 * reference from Razorpay/Stripe.
 */
@Entity
@Table(name = "payments", indexes = {
        @Index(name = "idx_payment_order",      columnList = "orderId",    unique = true),
        @Index(name = "idx_payment_customer",   columnList = "customerId"),
        @Index(name = "idx_payment_status",     columnList = "paymentStatus"),
        @Index(name = "idx_payment_gateway_tx", columnList = "gatewayTransactionId")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long paymentId;

    /** Cross-service reference to order-service Order */
    @Column(nullable = false, unique = true)
    private Long orderId;

    @Column(nullable = false)
    private Long customerId;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentMode paymentMode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    /** External gateway reference (Razorpay/Stripe payment ID) */
    @Column(length = 100)
    private String gatewayTransactionId;

    /** Gateway-specific order ID */
    @Column(length = 100)
    private String gatewayOrderId;

    /** Refund reference ID from the gateway */
    @Column(length = 100)
    private String refundTransactionId;

    @Column(precision = 10, scale = 2)
    private BigDecimal refundAmount;

    @Column(length = 3)
    @Builder.Default
    private String currency = "INR";

    /** Failure reason if status = FAILED */
    @Column(length = 255)
    private String failureReason;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime paidAt;
    private LocalDateTime refundedAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}