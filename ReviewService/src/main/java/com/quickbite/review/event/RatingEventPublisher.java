package com.quickbite.review.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Publishes rating update events after every review mutation.
 * Restaurant-service and delivery-service consume these events
 * to keep their avgRating fields in sync without polling.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class RatingEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.exchange.review}")
    private String reviewExchange;

    @Value("${rabbitmq.routing-key.restaurant-rating-update}")
    private String rkRestaurantRating;

    @Value("${rabbitmq.routing-key.agent-rating-update}")
    private String rkAgentRating;

    public void publishRestaurantRatingUpdate(Long restaurantId,
                                              Double newAvg, Long reviewCount) {
        RatingUpdateEvent event = RatingUpdateEvent.builder()
                .entityType("RESTAURANT")
                .entityId(restaurantId)
                .newAverageRating(newAvg)
                .reviewCount(reviewCount)
                .build();
        publish(rkRestaurantRating, event);
        log.info("Published restaurant rating update: restaurantId={}, avg={}", restaurantId, newAvg);
    }

    public void publishAgentRatingUpdate(Long agentId,
                                         Double newAvg, Long reviewCount) {
        RatingUpdateEvent event = RatingUpdateEvent.builder()
                .entityType("AGENT")
                .entityId(agentId)
                .newAverageRating(newAvg)
                .reviewCount(reviewCount)
                .build();
        publish(rkAgentRating, event);
        log.info("Published agent rating update: agentId={}, avg={}", agentId, newAvg);
    }

    private void publish(String routingKey, RatingUpdateEvent event) {
        try {
            rabbitTemplate.convertAndSend(reviewExchange, routingKey, event);
        } catch (Exception e) {
            // Non-fatal — downstream services will re-sync on next review submission
            log.error("Failed to publish rating event [{}]: {}", routingKey, e.getMessage());
        }
    }
}