package com.quickbite.restaurant.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;

/**
 * Payload for POST /api/v1/restaurants  (Restaurant Owner registers a restaurant)
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateRestaurantRequest {

    @NotBlank(message = "Restaurant name is required")
    @Size(min = 2, max = 150, message = "Name must be between 2 and 150 characters")
    private String name;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    @NotBlank(message = "Cuisine types are required (comma-separated)")
    @Size(max = 255, message = "Cuisine types string too long")
    private String cuisineTypes;

    @NotBlank(message = "Address is required")
    @Size(max = 300)
    private String addressLine;

    @NotBlank(message = "City is required")
    @Size(max = 100)
    private String city;

    @Size(max = 100)
    private String state;

    @Pattern(regexp = "^[1-9][0-9]{5}$", message = "Invalid Indian pincode")
    private String pincode;

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid 10-digit mobile number")
    private String phone;

    @Email(message = "Invalid email address")
    private String email;

    @NotNull(message = "Latitude is required")
    @DecimalMin(value = "-90.0",  message = "Latitude must be >= -90")
    @DecimalMax(value = "90.0",   message = "Latitude must be <= 90")
    private Double latitude;

    @NotNull(message = "Longitude is required")
    @DecimalMin(value = "-180.0", message = "Longitude must be >= -180")
    @DecimalMax(value = "180.0",  message = "Longitude must be <= 180")
    private Double longitude;

    @DecimalMin(value = "0.5",    message = "Delivery radius must be at least 0.5 km")
    @DecimalMax(value = "50.0",   message = "Delivery radius cannot exceed 50 km")
    @Builder.Default
    private Double deliveryRadiusKm = 5.0;

    @DecimalMin(value = "0.0",    message = "Min order amount cannot be negative")
    @Builder.Default
    private Double minOrderAmount = 0.0;

    @Min(value = 10,  message = "Estimated delivery must be at least 10 minutes")
    @Max(value = 120, message = "Estimated delivery cannot exceed 120 minutes")
    @Builder.Default
    private Integer estimatedDeliveryMin = 30;

    @DecimalMin(value = "0.0")
    @Builder.Default
    private Double deliveryFee = 0.0;

    private String bannerImageUrl;
    private String logoUrl;

    @Valid
    private List<OperatingHourRequest> operatingHours;
}