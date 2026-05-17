package com.quickbite.payment.entity;

public enum PaymentStatus {
    PENDING,    // Initiated but not confirmed
    PAID,       // Successfully completed
    FAILED,     // Processing error
    REFUNDED,   // Full refund issued
    PARTIALLY_REFUNDED  // Partial refund issued
}