package com.quickbite.order.event;

import com.quickbite.order.entity.OrderStatus;
import com.quickbite.order.entity.PaymentMode;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Serializable event published to RabbitMQ on every order status change.
 * Consumed by: notification-service, delivery-service, payment-service.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderEvent implements Serializable {

    private Long orderId;
    private Long customerId;
    private Long restaurantId;
    private Long deliveryAgentId;

    private OrderStatus newStatus;
    private OrderStatus previousStatus;

    private BigDecimal finalAmount;
    private PaymentMode paymentMode;
    private String deliveryAddress;
    private String promoCode;
    private Long restaurantOwnerId;

    /** Human-readable message for notification bodies */
    private String eventMessage;

    private LocalDateTime occurredAt;

    // ── Factory methods for common events ─────────────────────────────────────

    public static OrderEvent orderPlaced(Long orderId, Long customerId,
                                         Long restaurantId, Long restaurantOwnerId,
                                         BigDecimal amount,
                                         PaymentMode mode, String address) {
        return OrderEvent.builder()
                .orderId(orderId)
                .customerId(customerId)
                .restaurantId(restaurantId)
                .restaurantOwnerId(restaurantOwnerId)
                .newStatus(OrderStatus.PLACED)
                .previousStatus(null)
                .finalAmount(amount)
                .paymentMode(mode)
                .deliveryAddress(address)
                .eventMessage("Your order #" + orderId + " has been placed successfully!")
                .occurredAt(LocalDateTime.now())
                .build();
    }

    public static OrderEvent statusChanged(Long orderId, Long customerId,
                                           Long restaurantId, Long restaurantOwnerId,
                                           Long deliveryAgentId,
                                           OrderStatus prev, OrderStatus next,
                                           String message) {
        return OrderEvent.builder()
                .orderId(orderId)
                .customerId(customerId)
                .restaurantId(restaurantId)
                .restaurantOwnerId(restaurantOwnerId)
                .deliveryAgentId(deliveryAgentId)
                .previousStatus(prev)
                .newStatus(next)
                .eventMessage(message)
                .occurredAt(LocalDateTime.now())
                .build();
    }
}