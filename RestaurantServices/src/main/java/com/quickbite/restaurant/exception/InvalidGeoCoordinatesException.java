package com.quickbite.restaurant.exception;

public class InvalidGeoCoordinatesException extends RuntimeException {

    public InvalidGeoCoordinatesException(String message) {
        super(message);
    }
}
