package com.quickbite.order.client;

import com.quickbite.order.client.dto.ApiClientResponse;
import com.quickbite.order.client.dto.CartClientResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class CartServiceClientFallback implements CartServiceClient {

    @Override
    public ApiClientResponse<CartClientResponse> getCart(Long customerId) {
        log.error("cart-service unavailable — fallback for getCart(customerId={})", customerId);
        return new ApiClientResponse<>(false, "Cart service unavailable", null, 503);
    }

    @Override
    public ApiClientResponse<Void> clearCart(Long customerId) {
        log.error("cart-service unavailable — fallback for clearCart(customerId={})", customerId);
        return new ApiClientResponse<>(false, "Cart service unavailable", null, 503);
    }
}