package com.quickbite.order.dto.request;

import com.quickbite.order.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateOrderStatusRequest {

    @NotNull(message = "New status is required")
    private OrderStatus status;

    /** Optional reason — required only when status = CANCELLED */
    private String reason;
}