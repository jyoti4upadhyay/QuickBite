package com.quickbite.notification.entity;

/**
 * Categorises the purpose of a notification.
 * Maps to document section 4.9 (Notification-Service class diagram).
 */
public enum NotificationType {
    // Order lifecycle
    ORDER_PLACED,
    ORDER_CONFIRMED,
    ORDER_PREPARING,
    ORDER_PICKED_UP,
    ORDER_DELIVERED,
    ORDER_CANCELLED,

    // Payment events
    PAYMENT_SUCCESS,
    PAYMENT_REFUND,

    // Promotions and platform-wide broadcasts
    PROMO,
    BROADCAST,

    // Misc
    REVIEW_RECEIVED,
    SYSTEM
}