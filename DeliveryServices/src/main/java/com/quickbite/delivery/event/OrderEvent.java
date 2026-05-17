package com.quickbite.delivery.event;

import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Mirror of order-service OrderEvent — used to deserialize
 * RabbitMQ messages received from the order topic exchange.
 * Only fields needed by delivery-service are declared.
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderEvent implements Serializable {

    private Long orderId;
    private Long customerId;
    private Long restaurantId;
    private Long deliveryAgentId;

    private String newStatus;       // "CONFIRMED", "PICKED_UP", "DELIVERED"
    private String previousStatus;

    private BigDecimal finalAmount;
    private String deliveryAddress;
    private String eventMessage;
    private LocalDateTime occurredAt;
}
