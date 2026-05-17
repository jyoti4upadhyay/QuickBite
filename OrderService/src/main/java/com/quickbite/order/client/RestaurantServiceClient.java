package com.quickbite.order.client;

import com.quickbite.order.client.dto.ApiClientResponse;
import com.quickbite.order.client.dto.RestaurantClientResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@FeignClient(name = "restaurant-service")
public interface RestaurantServiceClient {

    @GetMapping("/api/v1/restaurants/{id}")
    ApiClientResponse<RestaurantClientResponse> getRestaurantById(
            @PathVariable("id") Long id
    );

    @PatchMapping("/api/v1/restaurants/{restaurantId}/revenue")
    ApiClientResponse<String> addRevenue(
            @PathVariable("restaurantId") Long restaurantId,
            @RequestParam BigDecimal amount
    );
}