package com.quickbite.order.client.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CartItemClientResponse {

    private Long cartItemId;
    private Long menuItemId;
    private String itemName;
    private BigDecimal basePrice;
    private BigDecimal discountedPrice;
    private BigDecimal effectivePrice;
    private Integer quantity;
    private BigDecimal lineTotal;
    private String customization;
    private String imageUrl;
    private Boolean isVeg;
}