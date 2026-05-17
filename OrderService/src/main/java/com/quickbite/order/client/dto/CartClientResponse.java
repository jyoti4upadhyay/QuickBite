package com.quickbite.order.client.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CartClientResponse {

    private Long cartId;
    private Long customerId;
    private Long restaurantId;
    private String promoCode;
    private BigDecimal subTotal;
    private BigDecimal discountAmount;
    private BigDecimal totalPrice;
    private Integer itemCount;
    private List<CartItemClientResponse> items;
}