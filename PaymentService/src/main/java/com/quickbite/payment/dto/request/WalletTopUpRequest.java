package com.quickbite.payment.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WalletTopUpRequest {

    // For CUSTOMER, controller will overwrite this from JWT.
    private Long customerId;

    @jakarta.validation.constraints.NotNull(message = "Amount is required")
    @DecimalMin(value = "1.00", message = "Minimum top-up amount is ₹1")
    @Digits(integer = 8, fraction = 2)
    private BigDecimal amount;

    private String description;
    private String referenceId;
}