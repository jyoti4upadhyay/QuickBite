package com.quickbite.order.dto.response;

import com.quickbite.order.entity.OrderStatus;
import com.quickbite.order.entity.PaymentMode;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponse {

    private Long orderId;

    private Long customerId;

    private Long restaurantId;

    private Long deliveryAgentId;

    // ── Financials ─────────────────────────
    private BigDecimal subTotal;
    private BigDecimal discountAmount;
    private BigDecimal finalAmount;

    private PaymentMode paymentMode;
    private String paymentTransactionId;

    // ── Status ─────────────────────────────
    private OrderStatus orderStatus;

    // ── Delivery ───────────────────────────
    private String deliveryAddress;
    private String specialInstructions;
    private Integer estimatedDeliveryMinutes;
    private String promoCode;

    // ── Timestamps ─────────────────────────
    private LocalDateTime orderDate;
    private LocalDateTime confirmedAt;
    private LocalDateTime preparingAt;
    private LocalDateTime pickedUpAt;
    private LocalDateTime deliveredAt;
    private LocalDateTime cancelledAt;

    // ── Item ───────────────
    private List<OrderItemResponse> orderItems;
    private Integer totalItems;

}
