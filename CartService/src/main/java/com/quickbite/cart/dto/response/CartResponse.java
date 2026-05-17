package com.quickbite.cart.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartResponse {

    private Long cartId;
    private Long customerId;
    private Long restaurantId;
    private String promoCode;
    private BigDecimal subTotal;
    private BigDecimal discountAmount;
    private BigDecimal totalPrice;
    private Integer itemCount;
    private List<CartItemResponse> items;
    private LocalDateTime updatedAt;
}