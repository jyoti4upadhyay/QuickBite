package com.quickbite.cart.client;

import com.quickbite.cart.dto.response.ApiClientResponse;
import com.quickbite.cart.dto.response.MenuItemClientResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Feign client for menu-service.
 * Resolves service name via Eureka ("menu-service").
 */
@FeignClient(
        name = "menu-service",
        fallback = MenuServiceClientFallback.class
)
public interface MenuServiceClient {

    @GetMapping("/api/v1/menu/items/{itemId}")
    ApiClientResponse<MenuItemClientResponse> getMenuItemById(@PathVariable("itemId") Long itemId);
}