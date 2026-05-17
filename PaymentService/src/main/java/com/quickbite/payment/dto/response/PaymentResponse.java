package com.quickbite.payment.dto.response;

import com.quickbite.payment.entity.PaymentMode;
import com.quickbite.payment.entity.PaymentStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PaymentResponse {

    private Long paymentId;
    private Long orderId;
    private Long customerId;
    private BigDecimal amount;
    private PaymentMode paymentMode;
    private PaymentStatus paymentStatus;
    private String gatewayTransactionId;
    private String gatewayOrderId;
    private String refundTransactionId;
    private BigDecimal refundAmount;
    private String currency;
    private String failureReason;
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;
    private LocalDateTime refundedAt;
}