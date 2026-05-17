package com.quickbite.notification.event;

import com.quickbite.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Consumes all order lifecycle events published by order-service.
 *
 * Each method listens to one queue. Queues are declared in RabbitMQConfig.
 * The routing key determines which status transition fired the event.
 *
 * Queue names MUST match order-service application.yaml exactly:
 *   quickbite.order.placed | quickbite.order.confirmed | ...
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventListener {

    private final NotificationService notificationService;

    /**
     * ORDER PLACED — customer just confirmed checkout.
     * Notifies: Customer (confirmation), Restaurant (new order alert).
     */
    @RabbitListener(queues = "${rabbitmq.queue.order-placed}")
    public void handleOrderPlaced(OrderEventMessage event) {
        log.info("[RabbitMQ] ORDER_PLACED received: orderId={}, customerId={}",
                event.getOrderId(), event.getCustomerId());
        try {
            String msg = event.getEventMessage() != null
                    ? event.getEventMessage()
                    : "Your order #" + event.getOrderId() + " has been placed! Waiting for restaurant confirmation.";

            notificationService.sendOrderNotification(
                    event.getCustomerId(),
                    event.getRestaurantOwnerId(),
                    null,
                    event.getOrderId(),
                    "PLACED",
                    msg
            );
        } catch (Exception e) {
            log.error("Failed to process ORDER_PLACED event for orderId={}: {}",
                    event.getOrderId(), e.getMessage(), e);
        }
    }

    /**
     * ORDER CONFIRMED — restaurant accepted the order.
     * Notifies: Customer.
     */
    @RabbitListener(queues = "${rabbitmq.queue.order-confirmed}")
    public void handleOrderConfirmed(OrderEventMessage event) {
        log.info("[RabbitMQ] ORDER_CONFIRMED received: orderId={}", event.getOrderId());
        try {
            String msg = event.getEventMessage() != null
                    ? event.getEventMessage()
                    : "Great news! Your order #" + event.getOrderId() + " has been confirmed by the restaurant.";

            notificationService.sendOrderNotification(
                    event.getCustomerId(),
                    null, null,
                    event.getOrderId(),
                    "CONFIRMED",
                    msg
            );
        } catch (Exception e) {
            log.error("Failed to process ORDER_CONFIRMED event: {}", e.getMessage(), e);
        }
    }

    /**
     * ORDER PREPARING — kitchen started preparing food.
     * Notifies: Customer.
     */
    @RabbitListener(queues = "${rabbitmq.queue.order-preparing}")
    public void handleOrderPreparing(OrderEventMessage event) {
        log.info("[RabbitMQ] ORDER_PREPARING received: orderId={}", event.getOrderId());
        try {
            String msg = event.getEventMessage() != null
                    ? event.getEventMessage()
                    : "Your food for order #" + event.getOrderId() + " is being prepared. Hang tight!";

            notificationService.sendOrderNotification(
                    event.getCustomerId(),
                    null, null,
                    event.getOrderId(),
                    "PREPARING",
                    msg
            );
        } catch (Exception e) {
            log.error("Failed to process ORDER_PREPARING event: {}", e.getMessage(), e);
        }
    }

    /**
     * ORDER PICKED UP — delivery agent collected from restaurant.
     * Notifies: Customer, Delivery Agent.
     */
    @RabbitListener(queues = "${rabbitmq.queue.order-picked-up}")
    public void handleOrderPickedUp(OrderEventMessage event) {
        log.info("[RabbitMQ] ORDER_PICKED_UP received: orderId={}, agentId={}",
                event.getOrderId(), event.getDeliveryAgentId());
        try {
            String msg = event.getEventMessage() != null
                    ? event.getEventMessage()
                    : "Your order #" + event.getOrderId() + " has been picked up and is on its way to you!";

            notificationService.sendOrderNotification(
                    event.getCustomerId(),
                    null,
                    event.getDeliveryAgentId(),
                    event.getOrderId(),
                    "PICKED_UP",
                    msg
            );
        } catch (Exception e) {
            log.error("Failed to process ORDER_PICKED_UP event: {}", e.getMessage(), e);
        }
    }

    /**
     * ORDER DELIVERED — delivery agent marked as delivered.
     * Notifies: Customer, prompts for review.
     */
    @RabbitListener(queues = "${rabbitmq.queue.order-delivered}")
    public void handleOrderDelivered(OrderEventMessage event) {
        log.info("[RabbitMQ] ORDER_DELIVERED received: orderId={}", event.getOrderId());
        try {
            String msg = event.getEventMessage() != null
                    ? event.getEventMessage()
                    : "Your order #" + event.getOrderId() + " has been delivered. Enjoy your meal! Rate us at quickbite.com/orders/" + event.getOrderId() + "/review";

            notificationService.sendOrderNotification(
                    event.getCustomerId(),
                    null,
                    event.getDeliveryAgentId(),
                    event.getOrderId(),
                    "DELIVERED",
                    msg
            );
        } catch (Exception e) {
            log.error("Failed to process ORDER_DELIVERED event: {}", e.getMessage(), e);
        }
    }

    /**
     * ORDER CANCELLED — customer or system cancelled the order.
     * Notifies: Customer, Restaurant.
     */
    @RabbitListener(queues = "${rabbitmq.queue.order-cancelled}")
    public void handleOrderCancelled(OrderEventMessage event) {
        log.info("[RabbitMQ] ORDER_CANCELLED received: orderId={}", event.getOrderId());
        try {
            String msg = event.getEventMessage() != null
                    ? event.getEventMessage()
                    : "Your order #" + event.getOrderId() + " has been cancelled. Refund will be processed within 3-5 business days.";

            notificationService.sendOrderNotification(
                    event.getCustomerId(),
                    event.getRestaurantOwnerId(),
                    null,
                    event.getOrderId(),
                    "CANCELLED",
                    msg
            );
        } catch (Exception e) {
            log.error("Failed to process ORDER_CANCELLED event: {}", e.getMessage(), e);
        }
    }

    /**
     * GENERIC NOTIFICATION — from the quickbite.notification.queue.
     * Handles any direct notification dispatch from order-service.
     */
    @RabbitListener(queues = "${rabbitmq.queue.notification}")
    public void handleDirectNotification(OrderEventMessage event) {
        log.info("[RabbitMQ] DIRECT_NOTIFICATION received: orderId={}", event.getOrderId());
        try {
            if (event.getNewStatus() != null) {
                notificationService.sendOrderNotification(
                        event.getCustomerId(),
                        event.getRestaurantOwnerId(),
                        event.getDeliveryAgentId(),
                        event.getOrderId(),
                        event.getNewStatus(),
                        event.getEventMessage()
                );
            }
        } catch (Exception e) {
            log.error("Failed to process DIRECT_NOTIFICATION event: {}", e.getMessage(), e);
        }
    }
}