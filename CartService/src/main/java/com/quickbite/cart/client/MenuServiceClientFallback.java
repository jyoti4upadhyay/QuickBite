package com.quickbite.cart.client;

import com.quickbite.cart.dto.response.ApiClientResponse;
import com.quickbite.cart.dto.response.MenuItemClientResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Fallback implementation for MenuServiceClient.
 * Invoked when menu-service is unreachable or returns an error.
 */
@Component
@Slf4j
public class MenuServiceClientFallback implements MenuServiceClient {

    @Override
    public ApiClientResponse<MenuItemClientResponse> getMenuItemById(Long itemId) {
        log.error("menu-service is unavailable. Fallback triggered for itemId={}", itemId);
        ApiClientResponse<MenuItemClientResponse> response = new ApiClientResponse<>();
        response.setSuccess(false);
        response.setMessage("Menu service is currently unavailable");
        return response;
    }
}