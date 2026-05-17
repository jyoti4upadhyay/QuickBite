package com.quickbite.notification.entity;

/**
 * Delivery channel for a notification.
 * A single logical event produces one Notification row per channel used.
 */
public enum NotificationChannel {
    APP,    // In-app notification centre (stored in DB, badge count)
    EMAIL,  // JavaMailSender → SMTP
    SMS     // Twilio / AWS SNS
}