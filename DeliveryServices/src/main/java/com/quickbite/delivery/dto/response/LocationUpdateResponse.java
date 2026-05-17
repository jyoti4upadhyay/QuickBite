package com.quickbite.delivery.dto.response;

import lombok.*;
import java.time.LocalDateTime;

/**
 * Broadcast payload pushed over WebSocket /topic/location/{orderId}
 * so the customer's tracking page receives real-time agent position.
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LocationUpdateResponse {

    private Long agentId;
    private Long orderId;
    private Double latitude;
    private Double longitude;
    private LocalDateTime updatedAt;
}
