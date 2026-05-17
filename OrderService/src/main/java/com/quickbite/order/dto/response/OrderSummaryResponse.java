package com.quickbite.order.dto.response;

import com.quickbite.order.entity.OrderStatus;
import com.quickbite.order.entity.PaymentMode;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderSummaryResponse {

    private Long orderId;
    private Long customerId;
    private Long restaurantId;
    private OrderStatus orderStatus;
    private BigDecimal finalAmount;
    private PaymentMode paymentMode;
    private Integer totalItems;
    private LocalDateTime orderDate;
    private String deliveryAddress;
}