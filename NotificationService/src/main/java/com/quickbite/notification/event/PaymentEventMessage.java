package com.quickbite.notification.event;

import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Mirrors payment events published by payment-service.
 * Exchange: quickbite.notification.exchange
 * Routing keys: payment.success | payment.refund
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PaymentEventMessage implements Serializable {

    private Long paymentId;
    private Long orderId;
    private Long customerId;

    private BigDecimal amount;
    private String paymentMode;        // CARD | UPI | WALLET | COD
    private String status;             // PAID | REFUNDED | FAILED
    private String transactionId;

    private String eventMessage;
    private LocalDateTime occurredAt;
}