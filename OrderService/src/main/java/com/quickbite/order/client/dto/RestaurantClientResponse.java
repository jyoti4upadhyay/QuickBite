package com.quickbite.order.client.dto;

import lombok.Data;

@Data
public class RestaurantClientResponse {
    private Long id;
    private Long ownerId;
    private String name;
}