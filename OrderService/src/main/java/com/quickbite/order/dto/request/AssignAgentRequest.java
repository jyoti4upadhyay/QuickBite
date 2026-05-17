package com.quickbite.order.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssignAgentRequest {

    @NotNull(message = "Delivery agent ID is required")
    private Long deliveryAgentId;
}