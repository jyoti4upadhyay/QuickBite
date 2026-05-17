package com.quickbite.restaurant.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Feign client – calls Review-Service to fetch the latest average rating.
 *
 * Used during restaurant profile enrichment (optional, rating is also
 * pushed via internal endpoint on new review submission).
 *
 * Circuit breaker / fallback can be added with Resilience4j.
 */
@FeignClient(name = "review-service", path = "/api/v1/reviews")
public interface ReviewServiceClient {

    @GetMapping("/average/restaurant/{restaurantId}")
    Double getAverageRatingForRestaurant(@PathVariable Long restaurantId);
}