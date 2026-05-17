package com.quickbite.delivery.dto.response;

import com.quickbite.delivery.entity.VehicleType;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DeliveryAgentResponse {

    private Long agentId;
    private Long userId;
    private String fullName;
    private String phone;
    private VehicleType vehicleType;
    private String vehicleNumber;
    private Boolean isAvailable;
    private Boolean isVerified;
    private Boolean isActive;
    private Double currentLatitude;
    private Double currentLongitude;
    private LocalDateTime lastLocationUpdateAt;
    private Double avgRating;
    private Integer totalDeliveries;
    private Integer totalRatings;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
