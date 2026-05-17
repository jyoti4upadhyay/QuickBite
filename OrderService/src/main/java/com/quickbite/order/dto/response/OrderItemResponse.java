package com.quickbite.order.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItemResponse {

    private Long orderItemId;
    private Long menuItemId;
    private String itemName;
    private BigDecimal priceAtOrder;
    private Integer quantity;
    private BigDecimal lineTotal;
    private String customization;
    private String imageUrl;
    private Boolean isVeg;
}