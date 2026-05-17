package com.quickbite.order.client.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ApiClientResponse<T> {

    private boolean success;
    private String message;
    private T data;
    private Integer statusCode;
}