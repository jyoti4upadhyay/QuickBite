package com.quickbite.payment.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Immutable ledger entry for every wallet credit/debit.
 * Never updated after creation — append-only audit trail.
 */
@Entity
@Table(name = "wallet_statements", indexes = {
        @Index(name = "idx_stmt_wallet",  columnList = "wallet_id"),
        @Index(name = "idx_stmt_order",   columnList = "orderId"),
        @Index(name = "idx_stmt_created", columnList = "createdAt")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class WalletStatement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long statementId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wallet_id", nullable = false)
    private Wallet wallet;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TransactionType transactionType; // CREDIT / DEBIT

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    /** Balance AFTER this transaction */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal balanceAfter;

    /** Description e.g. "Order #123 payment", "Refund for order #456", "Added money" */
    @Column(nullable = false, length = 255)
    private String description;

    /** Reference to the order this statement relates to (nullable for top-ups) */
    private Long orderId;

    /** Reference to the Payment record (nullable for top-ups) */
    private Long paymentId;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    public enum TransactionType { CREDIT, DEBIT }
}