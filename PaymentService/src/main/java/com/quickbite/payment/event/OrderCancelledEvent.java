package com.quickbite.payment.event;

import lombok.*;
import java.io.Serializable;
import java.math.BigDecimal;

/** Mirrors OrderEvent from order-service — only fields needed by payment-service */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderCancelledEvent implements Serializable {
    private Long orderId;
    private Long customerId;
    private Long restaurantId;
    private BigDecimal finalAmount;
    private String eventMessage;
}
