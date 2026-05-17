package com.quickbite.payment.entity;

public enum PaymentMode {
    COD,     // Cash on Delivery
    CARD,    // Debit/Credit card (via Razorpay/Stripe)
    UPI,     // Unified Payment Interface
    WALLET   // QuickBite internal wallet
}