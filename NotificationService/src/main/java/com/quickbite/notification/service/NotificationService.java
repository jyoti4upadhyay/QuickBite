package com.quickbite.notification.service;

import com.quickbite.notification.dto.request.BroadcastRequest;
import com.quickbite.notification.dto.request.SendNotificationRequest;
import com.quickbite.notification.dto.response.NotificationResponse;
import com.quickbite.notification.dto.response.UnreadCountResponse;
import com.quickbite.notification.entity.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Core business contract for the Notification-Service.
 * Implements the interface from case study section 4.9.
 */
public interface NotificationService {

    // ── Send ──────────────────────────────────────────────────────────────────

    /**
     * Send a single notification (in-app + optionally email/SMS)
     */
    NotificationResponse send(SendNotificationRequest request);

    /**
     * Admin broadcast to a list of recipients (or all users)
     */
    List<NotificationResponse> sendBulk(BroadcastRequest request);

    // ── Retrieval ─────────────────────────────────────────────────────────────

    List<NotificationResponse> getByRecipient(Long recipientId);

    Page<NotificationResponse> getByRecipientPaged(Long recipientId, Pageable pageable);

    List<NotificationResponse> getUnreadByRecipient(Long recipientId);

    List<NotificationResponse> getByType(Long recipientId, NotificationType type);

    NotificationResponse getById(Long notificationId);

    // ── Read state ────────────────────────────────────────────────────────────

    NotificationResponse markAsRead(Long notificationId, Long recipientId);

    int markAllAsRead(Long recipientId);

    UnreadCountResponse getUnreadCount(Long recipientId);

    // ── Delete ────────────────────────────────────────────────────────────────

    void deleteNotification(Long notificationId);

    // ── Admin ─────────────────────────────────────────────────────────────────

    Page<NotificationResponse> getAll(Pageable pageable);

    // ── Internal: called by event listeners ───────────────────────────────────

    void sendOrderNotification(Long customerId,
                               Long restaurantOwnerId,
                               Long agentId,
                               Long orderId,
                               String status,
                               String message);

    void sendPaymentNotification(Long customerId,
                                 Long orderId,
                                 Long paymentId,
                                 String amount,
                                 String mode,
                                 String status);
}