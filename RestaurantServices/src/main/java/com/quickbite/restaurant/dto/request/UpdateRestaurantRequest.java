package com.quickbite.restaurant.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

/**
 * Payload for PUT /api/v1/restaurants/{id}  (partial update, owner only)
 * All fields optional – only non-null values are applied.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateRestaurantRequest {

    @Size(min = 2, max = 150)
    private String name;

    @Size(max = 2000)
    private String description;

    @Size(max = 255)
    private String cuisineTypes;

    @Size(max = 300)
    private String addressLine;

    @Size(max = 100)
    private String city;

    @Size(max = 100)
    private String state;

    @Pattern(regexp = "^[1-9][0-9]{5}$")
    private String pincode;

    @Pattern(regexp = "^[6-9]\\d{9}$")
    private String phone;

    @Email
    private String email;

    @DecimalMin("0.5") @DecimalMax("50.0")
    private Double deliveryRadiusKm;

    @DecimalMin("0.0")
    private Double minOrderAmount;

    @Min(10) @Max(120)
    private Integer estimatedDeliveryMin;

    @DecimalMin("0.0")
    private Double deliveryFee;

    private String bannerImageUrl;
    private String logoUrl;
}