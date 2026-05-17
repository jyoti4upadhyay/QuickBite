package com.quickbite.delivery.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Entity
@Table(name = "delivery_agents", indexes = {
        @Index(name = "idx_agent_user", columnList = "userId", unique = true),
        @Index(name = "idx_agent_available", columnList = "isAvailable"),
        @Index(name = "idx_agent_verified", columnList = "isVerified")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeliveryAgent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long agentId;

    @Column(nullable = false, unique = true)
    private Long userId;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, length = 15)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private VehicleType vehicleType = VehicleType.BIKE;

    @Column(nullable = false, length = 20)
    private String vehicleNumber;

    @Column(length = 512)
    private String documentUrl;

    // Status
    @Column(nullable = false)
    @Builder.Default
    private Boolean isAvailable = false;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isVerified = false;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    // Location
    private Double currentLatitude;
    private Double currentLongitude;
    private LocalDateTime lastLocationUpdateAt;

    // Stats ✅ FIXED
    @Column(precision = 3, scale = 2)
    @Builder.Default
    private BigDecimal avgRating = BigDecimal.valueOf(0.0);

    @Builder.Default
    private Integer totalDeliveries = 0;

    @Builder.Default
    private Integer totalRatings = 0;

    // Timestamps
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;


    // Methods
    public void updateLocation(Double lat, Double lng) {
        this.currentLatitude = lat;
        this.currentLongitude = lng;
        this.lastLocationUpdateAt = LocalDateTime.now();
    }

    // ✅ FIXED rating logic
    public void updateRating(Double newRating) {
        this.totalRatings++;

        BigDecimal total = this.avgRating.multiply(BigDecimal.valueOf(this.totalRatings - 1))
                .add(BigDecimal.valueOf(newRating));

        this.avgRating = total.divide(
                BigDecimal.valueOf(this.totalRatings),
                2,
                RoundingMode.HALF_UP
        );
    }

    public void incrementDeliveries() {
        this.totalDeliveries++;
    }
}