package com.quickbite.order.entity;

public enum OrderStatus {

    PLACED,
    CONFIRMED,
    PREPARING,
    READY_FOR_PICKUP,
    PICKED_UP,
    ON_THE_WAY,
    DELIVERED,
    CANCELLED;

    public boolean canTransitionTo(OrderStatus next) {
        return switch (this) {
            case PLACED -> next == CONFIRMED || next == CANCELLED;
            case CONFIRMED -> next == PREPARING || next == CANCELLED;
            case PREPARING -> next == READY_FOR_PICKUP;
            case READY_FOR_PICKUP -> next == PICKED_UP;
            case PICKED_UP -> next == ON_THE_WAY;
            case ON_THE_WAY -> next == DELIVERED;
            default -> false;
        };
    }
}