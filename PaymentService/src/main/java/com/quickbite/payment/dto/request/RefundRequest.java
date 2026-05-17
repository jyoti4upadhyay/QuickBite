package com.quickbite.payment.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RefundRequest {

    @NotNull(message = "Order ID is required")
    private Long orderId;

    /** If null, full refund is issued */
    @DecimalMin(value = "0.01", message = "Refund amount must be greater than 0")
    @Digits(integer = 8, fraction = 2)
    private BigDecimal refundAmount;

    private String reason;

    /**
     * Where to send the refund:
     * ORIGINAL_MODE = back to card/UPI gateway
     * WALLET        = credit to QuickBite wallet (faster)
     */
    @Builder.Default
    private RefundDestination destination = RefundDestination.WALLET;

    public enum RefundDestination { ORIGINAL_MODE, WALLET }
}