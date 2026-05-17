package com.quickbite.cart.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartItemResponse {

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