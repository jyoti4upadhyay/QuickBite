package com.quickbite.notification.service;

import com.quickbite.notification.dto.request.BroadcastRequest;
import com.quickbite.notification.dto.request.SendNotificationRequest;
import com.quickbite.notification.dto.response.NotificationResponse;
import com.quickbite.notification.dto.response.UnreadCountResponse;
import com.quickbite.notification.entity.Notification;
import com.quickbite.notification.entity.NotificationChannel;
import com.quickbite.notification.entity.NotificationType;
import com.quickbite.notification.exception.ResourceNotFoundException;
import com.quickbite.notification.mapper.NotificationMapper;
import com.quickbite.notification.repository.NotificationRepository;
import com.quickbite.notification.service.EmailService;
import com.quickbite.notification.service.NotificationService;
import com.quickbite.notification.service.SmsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;
    private final EmailService emailService;
    private final SmsService smsService;

    // ─────────────────────────────────────────────────────────────────────────
    //  SEND
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    public NotificationResponse send(SendNotificationRequest req) {
        log.info("Sending {} notification via {} to recipientId={}",
                req.getType(), req.getChannel(), req.getRecipientId());

        Notification notification = Notification.builder()
                .recipientId(req.getRecipientId())
                .type(req.getType())
                .title(req.getTitle())
                .message(req.getMessage())
                .channel(req.getChannel())
                .relatedId(req.getRelatedId())
                .relatedType(req.getRelatedType())
                .deepLinkUrl(req.getDeepLinkUrl())
                .isRead(false)
                .isDelivered(false)
                .build();

        boolean delivered = true;
        String failureReason = null;

        try {
            switch (req.getChannel()) {
                case APP -> { /* In-app: just persist, no external call */ }
                case EMAIL -> {
                    if (req.getRecipientEmail() != null) {
                        emailService.sendEmail(req.getRecipientEmail(),
                                req.getTitle(), req.getMessage());
                    } else {
                        log.warn("EMAIL notification requested but no recipientEmail provided");
                        delivered = false;
                        failureReason = "No recipient email provided";
                    }
                }
                case SMS -> {
                    if (req.getRecipientPhone() != null) {
                        smsService.sendSms(req.getRecipientPhone(),
                                smsService.buildOrderSms(req.getRelatedId(), req.getMessage()));
                    } else {
                        log.warn("SMS notification requested but no recipientPhone provided");
                        delivered = false;
                        failureReason = "No recipient phone provided";
                    }
                }
            }
        } catch (Exception e) {
            log.error("Failed to deliver {} notification: {}", req.getChannel(), e.getMessage());
            delivered = false;
            failureReason = e.getMessage();
        }

        notification.setIsDelivered(delivered);
        notification.setFailureReason(failureReason);
        Notification saved = notificationRepository.save(notification);
        log.debug("Notification persisted with ID: {}", saved.getNotificationId());
        return notificationMapper.toResponse(saved);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  BROADCAST (Admin)
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    public List<NotificationResponse> sendBulk(BroadcastRequest req) {
        log.info("Broadcasting notification to {} recipients",
                req.getRecipientIds() == null ? "ALL" : req.getRecipientIds().size());

        List<Long> recipients = req.getRecipientIds() != null
                ? req.getRecipientIds()
                : List.of(); // In production, fetch all user IDs from auth-service

        if (recipients.isEmpty()) {
            log.warn("Broadcast called with empty recipient list — nothing sent.");
            return List.of();
        }

        List<Notification> notifications = new ArrayList<>();
        for (Long recipientId : recipients) {
            Notification n = Notification.builder()
                    .recipientId(recipientId)
                    .type(NotificationType.BROADCAST)
                    .title(req.getTitle())
                    .message(req.getMessage())
                    .channel(NotificationChannel.APP)
                    .deepLinkUrl(req.getDeepLinkUrl())
                    .isRead(false)
                    .isDelivered(true)
                    .build();
            notifications.add(n);
        }

        List<Notification> saved = notificationRepository.saveAll(notifications);
        log.info("Broadcast sent to {} recipients", saved.size());
        return notificationMapper.toResponseList(saved);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  ORDER EVENT HELPER (called by RabbitMQ listeners)
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    public void sendOrderNotification(Long customerId, Long restaurantOwnerId, Long agentId,
                                      Long orderId, String status, String message) {
        log.info("Processing order notification: orderId={}, status={}, customerId={}",
                orderId, status, customerId);

        NotificationType type = resolveOrderNotificationType(status);
        String title = buildOrderTitle(status, orderId);
        String deepLink = "https://quickbite.com/orders/" + orderId;

        // 1. In-app notification for customer
        if (customerId != null) {
            saveAppNotification(customerId, type, title, message, orderId, "ORDER", deepLink);
        }

        // 2. In-app notification for restaurant owner (on PLACED / CONFIRMED)
        if (restaurantOwnerId != null && (
                status.equals("PLACED") || status.equals("CONFIRMED") || status.equals("CANCELLED"))) {
            String restaurantTitle = "Order #" + orderId + " — " + formatStatus(status);
            String restaurantMsg   = status.equals("PLACED")
                    ? "New order #" + orderId + " received! Please confirm."
                    : message;
            saveAppNotification(restaurantOwnerId, type, restaurantTitle, restaurantMsg,
                    orderId, "ORDER", deepLink);
        }

        // 3. In-app notification for delivery agent (on PICKED_UP / DELIVERED)
        if (agentId != null && (
                status.equals("PICKED_UP") || status.equals("DELIVERED"))) {
            saveAppNotification(agentId, type, title, message, orderId, "ORDER", deepLink);
        }

        // Note: email/SMS is sent by the event listener after looking up
        // user contact details (not done here to keep this method lightweight)
    }

    @Override
    public void sendPaymentNotification(Long customerId, Long orderId,
                                        Long paymentId, String amount, String mode, String status) {
        log.info("Processing payment notification: paymentId={}, status={}", paymentId, status);

        NotificationType type = status.equalsIgnoreCase("REFUNDED")
                ? NotificationType.PAYMENT_REFUND
                : NotificationType.PAYMENT_SUCCESS;

        String title = status.equalsIgnoreCase("REFUNDED")
                ? "Refund Processed for Order #" + orderId
                : "Payment Confirmed for Order #" + orderId;

        String message = emailService.buildPaymentEmailBody(orderId, amount, mode, status);
        String deepLink = "https://quickbite.com/payments/order/" + orderId;

        if (customerId != null) {
            saveAppNotification(customerId, type, title,
                    "Payment of ₹" + amount + " via " + mode + " is " + status.toLowerCase() + ".",
                    paymentId, "PAYMENT", deepLink);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  READ STATE
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    public NotificationResponse markAsRead(Long notificationId, Long recipientId) {
        Notification notification = findOrThrow(notificationId);

        if (!notification.getRecipientId().equals(recipientId)) {
            throw new com.quickbite.notification.exception.NotificationException(
                    "Cannot mark another user's notification as read");
        }

        if (!notification.getIsRead()) {
            notificationRepository.markAsRead(notificationId, recipientId, LocalDateTime.now());
            notification.setIsRead(true);
            notification.setReadAt(LocalDateTime.now());
        }
        return notificationMapper.toResponse(notification);
    }

    @Override
    public int markAllAsRead(Long recipientId) {
        int count = notificationRepository.markAllAsRead(recipientId, LocalDateTime.now());
        log.info("Marked {} notifications as read for recipientId={}", count, recipientId);
        return count;
    }

    @Override
    @Transactional(readOnly = true)
    public UnreadCountResponse getUnreadCount(Long recipientId) {
        long count = notificationRepository.countByRecipientIdAndIsReadFalseAndChannel(
                recipientId, NotificationChannel.APP);
        return UnreadCountResponse.builder()
                .recipientId(recipientId)
                .unreadCount(count)
                .build();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  RETRIEVAL
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> getByRecipient(Long recipientId) {
        return notificationMapper.toResponseList(
                notificationRepository.findByRecipientIdOrderBySentAtDesc(recipientId));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<NotificationResponse> getByRecipientPaged(Long recipientId, Pageable pageable) {
        return notificationRepository.findByRecipientIdOrderBySentAtDesc(recipientId, pageable)
                .map(notificationMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> getUnreadByRecipient(Long recipientId) {
        return notificationMapper.toResponseList(
                notificationRepository.findByRecipientIdAndIsReadFalseOrderBySentAtDesc(recipientId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> getByType(Long recipientId, NotificationType type) {
        return notificationMapper.toResponseList(
                notificationRepository.findByRecipientIdAndTypeOrderBySentAtDesc(recipientId, type));
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationResponse getById(Long notificationId) {
        return notificationMapper.toResponse(findOrThrow(notificationId));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<NotificationResponse> getAll(Pageable pageable) {
        return notificationRepository.findAllByOrderBySentAtDesc(pageable)
                .map(notificationMapper::toResponse);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  DELETE
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    public void deleteNotification(Long notificationId) {
        if (!notificationRepository.existsById(notificationId)) {
            throw new ResourceNotFoundException("Notification not found: " + notificationId);
        }
        notificationRepository.deleteById(notificationId);
        log.info("Notification deleted: {}", notificationId);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Private helpers
    // ─────────────────────────────────────────────────────────────────────────

    private Notification findOrThrow(Long id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found: " + id));
    }

    private void saveAppNotification(Long recipientId, NotificationType type,
                                     String title, String message,
                                     Long relatedId, String relatedType, String deepLink) {
        Notification n = Notification.builder()
                .recipientId(recipientId)
                .type(type)
                .title(title)
                .message(message)
                .channel(NotificationChannel.APP)
                .relatedId(relatedId)
                .relatedType(relatedType)
                .deepLinkUrl(deepLink)
                .isRead(false)
                .isDelivered(true)
                .build();
        notificationRepository.save(n);
    }

    private NotificationType resolveOrderNotificationType(String status) {
        return switch (status.toUpperCase()) {
            case "PLACED"     -> NotificationType.ORDER_PLACED;
            case "CONFIRMED"  -> NotificationType.ORDER_CONFIRMED;
            case "PREPARING"  -> NotificationType.ORDER_PREPARING;
            case "PICKED_UP"  -> NotificationType.ORDER_PICKED_UP;
            case "DELIVERED"  -> NotificationType.ORDER_DELIVERED;
            case "CANCELLED"  -> NotificationType.ORDER_CANCELLED;
            default           -> NotificationType.SYSTEM;
        };
    }

    private String buildOrderTitle(String status, Long orderId) {
        return switch (status.toUpperCase()) {
            case "PLACED"     -> "Order #" + orderId + " Placed!";
            case "CONFIRMED"  -> "Order #" + orderId + " Confirmed";
            case "PREPARING"  -> "Your Food is Being Prepared";
            case "PICKED_UP"  -> "Order Picked Up by Delivery Agent";
            case "DELIVERED"  -> "Order #" + orderId + " Delivered!";
            case "CANCELLED"  -> "Order #" + orderId + " Cancelled";
            default           -> "Order Update";
        };
    }

    private String formatStatus(String status) {
        return status.replace("_", " ");
    }
}