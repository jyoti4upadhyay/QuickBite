package com.quickbite.review.event;

import lombok.*;

import java.io.Serializable;

/**
 * Published to RabbitMQ after every review submission or update.
 * Consumed by:
 *   - restaurant-service  → updates Restaurant.avgRating
 *   - delivery-service    → updates DeliveryAgent.avgRating
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RatingUpdateEvent implements Serializable {

    /** "RESTAURANT" or "AGENT" */
    private String entityType;

    private Long entityId;

    /** The newly computed average rating */
    private Double newAverageRating;

    /** Total number of active reviews used in the average */
    private Long reviewCount;
}