package com.quickbite.delivery.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UpdateAvailabilityRequest {

    @NotNull(message = "Availability status is required")
    private Boolean isAvailable;
}
