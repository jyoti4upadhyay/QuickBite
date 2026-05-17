package com.quickbite.delivery.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class NearbyAgentsRequest {

    @NotNull(message = "Latitude is required")
    @DecimalMin(value = "-90.0")  @DecimalMax(value = "90.0")
    private Double latitude;

    @NotNull(message = "Longitude is required")
    @DecimalMin(value = "-180.0") @DecimalMax(value = "180.0")
    private Double longitude;

    /** Search radius in kilometres — default 5 km */
    @Builder.Default
    @DecimalMin(value = "0.1") @DecimalMax(value = "50.0")
    private Double radiusKm = 5.0;

    /** Max agents to return */
    @Builder.Default
    @Min(1) @Max(20)
    private Integer limit = 10;
}
