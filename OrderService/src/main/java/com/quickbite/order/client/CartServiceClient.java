package com.quickbite.order.client;

import com.quickbite.order.client.dto.ApiClientResponse;
import com.quickbite.order.client.dto.CartClientResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 * Feign client for cart-service.
 * Used to snapshot cart contents at checkout and clear the cart post-order.
 */
@FeignClient(
        name = "cart-service",
        fallback = CartServiceClientFallback.class
)
public interface CartServiceClient {

    @GetMapping("/api/v1/cart/{customerId}")
    ApiClientResponse<CartClientResponse> getCart(@PathVariable("customerId") Long customerId);

    @DeleteMapping("/api/v1/cart/{customerId}")
    ApiClientResponse<Void> clearCart(@PathVariable("customerId") Long customerId);
}