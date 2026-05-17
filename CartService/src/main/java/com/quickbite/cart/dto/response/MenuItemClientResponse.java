package com.quickbite.cart.dto.response;

import lombok.*;

import java.math.BigDecimal;

/**
 * Mirrors MenuItemResponse from menu-service.
 * Only fields needed by the Cart service are mapped here.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MenuItemClientResponse {

    private Long itemId;
    private Long restaurantId;
    private Long categoryId;
    private String name;
    private BigDecimal price;
    private BigDecimal discountedPrice;
    private BigDecimal effectivePrice;
    private String imageUrl;
    private Boolean isVeg;
    private Boolean isAvailable;
    private Boolean isActive;
}