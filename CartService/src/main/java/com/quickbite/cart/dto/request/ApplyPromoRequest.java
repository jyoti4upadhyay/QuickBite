package com.quickbite.cart.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplyPromoRequest {

    @NotBlank(message = "Promo code is required")
    @Size(min = 3, max = 50, message = "Promo code must be between 3 and 50 characters")
    private String promoCode;
}