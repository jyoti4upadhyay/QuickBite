package com.quickbite.order.dto.request;

import com.quickbite.order.entity.PaymentMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlaceOrderRequest {

    // Controller overwrites this from JWT for CUSTOMER.
    private Long customerId;

    @NotNull(message = "Payment mode is required")
    private PaymentMode paymentMode;

    @NotBlank(message = "Delivery address is required")
    @Size(max = 500, message = "Delivery address must not exceed 500 characters")
    private String deliveryAddress;

    @Size(max = 255, message = "Special instructions must not exceed 255 characters")
    private String specialInstructions;

    @Size(max = 50, message = "Promo code must not exceed 50 characters")
    private String promoCode;
}