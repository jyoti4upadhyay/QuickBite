package com.quickbite.order.dto.request;

import com.quickbite.order.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateDeliveryStatusRequest {

    @NotNull(message = "Status is required")
    private OrderStatus status;

    private Long deliveryAgentId;
}