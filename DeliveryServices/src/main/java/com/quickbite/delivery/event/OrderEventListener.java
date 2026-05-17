package com.quickbite.delivery.event;

import com.quickbite.delivery.dto.request.UpdateRatingRequest;
import com.quickbite.delivery.service.DeliveryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Listens to order lifecycle events from order-service via RabbitMQ.
 *
 * ORDER_CONFIRMED → assign the named agent (mark as busy / unavailable)
 * ORDER_DELIVERED → complete delivery (mark agent free + increment count)
 *
 * This keeps delivery-service in sync without polling order-service.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventListener {

    private final DeliveryService deliveryService;

    /**
     * When an order is CONFIRMED and an agent is already assigned,
     * mark the agent as busy so they don't get assigned another order.
     */
    @RabbitListener(queues = "${rabbitmq.queue.order-confirmed}")
    public void handleOrderConfirmed(OrderEvent event) {
        log.info("Received ORDER_CONFIRMED event — orderId={}, agentId={}",
                event.getOrderId(), event.getDeliveryAgentId());

        if (event.getDeliveryAgentId() != null) {
            try {
                deliveryService.assignOrder(event.getDeliveryAgentId());
                log.info("Agent {} marked busy for orderId={}",
                        event.getDeliveryAgentId(), event.getOrderId());
            } catch (Exception e) {
                log.error("Failed to mark agent {} busy: {}", event.getDeliveryAgentId(), e.getMessage());
            }
        }
    }

    /**
     * When order is DELIVERED, free the agent and increment their delivery count.
     */
    @RabbitListener(queues = "${rabbitmq.queue.order-delivered}")
    public void handleOrderDelivered(OrderEvent event) {
        log.info("Received ORDER_DELIVERED event — orderId={}, agentId={}",
                event.getOrderId(), event.getDeliveryAgentId());

        if (event.getDeliveryAgentId() != null) {
            try {
                deliveryService.completeDelivery(event.getDeliveryAgentId());
                log.info("Agent {} freed after completing orderId={}",
                        event.getDeliveryAgentId(), event.getOrderId());
            } catch (Exception e) {
                log.error("Failed to complete delivery for agent {}: {}",
                        event.getDeliveryAgentId(), e.getMessage());
            }
        }
    }

    /**
     * PICKED_UP event — log for audit trail.
     * In production: notify customer via WebSocket that agent is en route.
     */
    @RabbitListener(queues = "${rabbitmq.queue.order-picked-up}")
    public void handleOrderPickedUp(OrderEvent event) {
        log.info("ORDER_PICKED_UP — orderId={} by agentId={}",
                event.getOrderId(), event.getDeliveryAgentId());
        // WebSocket notification to customer is handled separately
        // by the agent calling updateLocation() — the STOMP push covers this
    }
}
