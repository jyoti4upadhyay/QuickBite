package com.quickbite.order.event;

import com.quickbite.order.entity.Order;
import com.quickbite.order.entity.OrderStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Centralized publisher for all order lifecycle events.
 * Each status transition publishes to a dedicated routing key
 * on the order topic exchange.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.exchange.order}")
    private String orderExchange;

    @Value("${rabbitmq.exchange.notification}")
    private String notificationExchange;

    @Value("${rabbitmq.routing-key.order-placed}")
    private String rkPlaced;

    @Value("${rabbitmq.routing-key.order-confirmed}")
    private String rkConfirmed;

    @Value("${rabbitmq.routing-key.order-preparing}")
    private String rkPreparing;

    @Value("${rabbitmq.routing-key.order-picked-up}")
    private String rkPickedUp;

    @Value("${rabbitmq.routing-key.order-delivered}")
    private String rkDelivered;

    @Value("${rabbitmq.routing-key.order-cancelled}")
    private String rkCancelled;

    @Value("${rabbitmq.routing-key.notification}")
    private String rkNotification;

    // ═══════════════════════════════════════════════════════════════════
    // Public publish methods
    // ═══════════════════════════════════════════════════════════════════

    public void publishOrderPlaced(
            Order order,
            Long restaurantOwnerId
    ) {

        OrderEvent event = OrderEvent.orderPlaced(
                order.getOrderId(),
                order.getCustomerId(),
                order.getRestaurantId(),
                restaurantOwnerId,
                order.getFinalAmount(),
                order.getPaymentMode(),
                order.getDeliveryAddress()
        );

        publish(orderExchange, rkPlaced, event);

        publishNotification(event);

        log.info(
                "Published ORDER_PLACED event for orderId={}",
                order.getOrderId()
        );
    }

    public void publishOrderConfirmed(
            Order order,
            Long restaurantOwnerId
    ) {

        OrderEvent event = buildStatusEvent(
                order,
                restaurantOwnerId,
                OrderStatus.PLACED,
                OrderStatus.CONFIRMED,
                "Your order #" + order.getOrderId()
                        + " has been confirmed by the restaurant!"
        );

        publish(orderExchange, rkConfirmed, event);

        publishNotification(event);

        log.info(
                "Published ORDER_CONFIRMED event for orderId={}",
                order.getOrderId()
        );
    }

    public void publishOrderPreparing(
            Order order,
            Long restaurantOwnerId
    ) {

        OrderEvent event = buildStatusEvent(
                order,
                restaurantOwnerId,
                OrderStatus.CONFIRMED,
                OrderStatus.PREPARING,
                "The restaurant is now preparing your order #"
                        + order.getOrderId() + "."
        );

        publish(orderExchange, rkPreparing, event);

        publishNotification(event);

        log.info(
                "Published ORDER_PREPARING event for orderId={}",
                order.getOrderId()
        );
    }

    public void publishOrderPickedUp(
            Order order,
            Long restaurantOwnerId
    ) {

        OrderEvent event = buildStatusEvent(
                order,
                restaurantOwnerId,
                OrderStatus.READY_FOR_PICKUP,
                OrderStatus.PICKED_UP,
                "Your order #" + order.getOrderId()
                        + " has been picked up by the delivery partner!"
        );

        publish(orderExchange, rkPickedUp, event);

        publishNotification(event);

        log.info(
                "Published ORDER_PICKED_UP event for orderId={}",
                order.getOrderId()
        );
    }

    public void publishOrderDelivered(
            Order order,
            Long restaurantOwnerId
    ) {

        OrderEvent event = buildStatusEvent(
                order,
                restaurantOwnerId,
                OrderStatus.ON_THE_WAY,
                OrderStatus.DELIVERED,
                "Order #" + order.getOrderId()
                        + " delivered! Enjoy your meal 🍽"
        );

        publish(orderExchange, rkDelivered, event);

        publishNotification(event);

        log.info(
                "Published ORDER_DELIVERED event for orderId={}",
                order.getOrderId()
        );
    }

    public void publishOrderCancelled(
            Order order,
            Long restaurantOwnerId
    ) {

        OrderEvent event = buildStatusEvent(
                order,
                restaurantOwnerId,
                order.getOrderStatus(),
                OrderStatus.CANCELLED,
                "Your order #" + order.getOrderId()
                        + " has been cancelled."
        );

        publish(orderExchange, rkCancelled, event);

        publishNotification(event);

        log.info(
                "Published ORDER_CANCELLED event for orderId={}",
                order.getOrderId()
        );
    }

    // ═══════════════════════════════════════════════════════════════════
    // Private helpers
    // ═══════════════════════════════════════════════════════════════════

    private OrderEvent buildStatusEvent(
            Order order,
            Long restaurantOwnerId,
            OrderStatus prev,
            OrderStatus next,
            String message
    ) {

        return OrderEvent.statusChanged(
                order.getOrderId(),
                order.getCustomerId(),
                order.getRestaurantId(),
                restaurantOwnerId,
                order.getDeliveryAgentId(),
                prev,
                next,
                message
        );
    }

    private void publish(
            String exchange,
            String routingKey,
            OrderEvent event
    ) {

        try {

            rabbitTemplate.convertAndSend(
                    exchange,
                    routingKey,
                    event
            );

        } catch (Exception e) {

            log.error(
                    "Failed to publish event [{}] to exchange [{}]: {}",
                    routingKey,
                    exchange,
                    e.getMessage()
            );
        }
    }

    private void publishNotification(OrderEvent event) {

        try {

            rabbitTemplate.convertAndSend(
                    notificationExchange,
                    rkNotification,
                    event
            );

        } catch (Exception e) {

            log.error(
                    "Failed to publish notification event: {}",
                    e.getMessage()
            );
        }
    }
}