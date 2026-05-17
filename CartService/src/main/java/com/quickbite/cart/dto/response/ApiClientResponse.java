package com.quickbite.cart.dto.response;

import lombok.*;

/**
 * Wrapper matching the ApiResponse<T> envelope returned by every
 * QuickBite microservice so Feign can deserialize them uniformly.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApiClientResponse<T> {

    private boolean success;
    private String message;
    private T data;
    private Integer statusCode;
}