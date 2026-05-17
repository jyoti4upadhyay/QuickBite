package com.quickbite.restaurant.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Full restaurant profile response – returned to customers, owners, and admin.
 * distanceKm is populated only for geo-search results.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RestaurantResponse {

    private Long id;
    private Long ownerId;
    private String name;
    private String description;
    private String cuisineTypes;
    private String addressLine;
    private String city;
    private String state;
    private String pincode;
    private String phone;
    private String email;

    private Double latitude;
    private Double longitude;
    private Double deliveryRadiusKm;
    private Double minOrderAmount;
    private Integer estimatedDeliveryMin;
    private Double deliveryFee;

    private Boolean isApproved;
    private String approvalNote;
    private Boolean isOpen;
    private Boolean isActive;

    private Double avgRating;
    private Integer totalRatings;

    private String bannerImageUrl;
    private String logoUrl;

    private List<OperatingHourResponse> operatingHours;

    /** Populated only in geo-proximity search results */
    private Double distanceKm;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ── Nested DTO ──────────────────────────────────────────────────────────

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class OperatingHourResponse {
        private Long id;
        private DayOfWeek dayOfWeek;
        private LocalTime openTime;
        private LocalTime closeTime;
        private Boolean isClosed;
    }
}