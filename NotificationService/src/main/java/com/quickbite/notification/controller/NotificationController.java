package com.quickbite.notification.controller;

import com.quickbite.notification.dto.request.BroadcastRequest;
import com.quickbite.notification.dto.request.SendNotificationRequest;
import com.quickbite.notification.dto.response.NotificationResponse;
import com.quickbite.notification.dto.response.UnreadCountResponse;
import com.quickbite.notification.entity.NotificationType;
import com.quickbite.notification.service.NotificationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/send")
    @PreAuthorize("hasRole('ADMIN')")
    public NotificationResponse send(@Valid @RequestBody SendNotificationRequest request) {
        return notificationService.send(request);
    }

    @PostMapping("/broadcast")
    @PreAuthorize("hasRole('ADMIN')")
    public List<NotificationResponse> broadcast(@Valid @RequestBody BroadcastRequest request) {
        return notificationService.sendBulk(request);
    }

    @PostMapping("/order")
    @PreAuthorize("hasRole('ADMIN')")
    public void sendOrderNotification(
            @RequestParam Long customerId,
            @RequestParam(required = false) Long restaurantId,
            @RequestParam(required = false) Long agentId,
            @RequestParam Long orderId,
            @RequestParam String status,
            @RequestParam String message
    ) {
        notificationService.sendOrderNotification(
                customerId, restaurantId, agentId, orderId, status, message
        );
    }

    @PostMapping("/payment")
    @PreAuthorize("hasRole('ADMIN')")
    public void sendPaymentNotification(
            @RequestParam Long customerId,
            @RequestParam Long orderId,
            @RequestParam Long paymentId,
            @RequestParam String amount,
            @RequestParam String mode,
            @RequestParam String status
    ) {
        notificationService.sendPaymentNotification(
                customerId, orderId, paymentId, amount, mode, status
        );
    }

    @PutMapping("/{notificationId}/read")
    @PreAuthorize("hasRole('ADMIN') or #recipientId == authentication.principal")
    public NotificationResponse markAsRead(
            @PathVariable Long notificationId,
            @RequestParam Long recipientId
    ) {
        return notificationService.markAsRead(notificationId, recipientId);
    }

    @PutMapping("/read-all")
    @PreAuthorize("hasRole('ADMIN') or #recipientId == authentication.principal")
    public int markAllAsRead(@RequestParam Long recipientId) {
        return notificationService.markAllAsRead(recipientId);
    }

    @GetMapping("/unread-count")
    @PreAuthorize("hasRole('ADMIN') or #recipientId == authentication.principal")
    public UnreadCountResponse getUnreadCount(@RequestParam Long recipientId) {
        return notificationService.getUnreadCount(recipientId);
    }

    @GetMapping("/user/{recipientId}")
    @PreAuthorize("hasRole('ADMIN') or #recipientId == authentication.principal")
    public List<NotificationResponse> getByRecipient(@PathVariable Long recipientId) {
        return notificationService.getByRecipient(recipientId);
    }

    @GetMapping("/user/{recipientId}/paged")
    @PreAuthorize("hasRole('ADMIN') or #recipientId == authentication.principal")
    public Page<NotificationResponse> getByRecipientPaged(
            @PathVariable Long recipientId,
            Pageable pageable
    ) {
        return notificationService.getByRecipientPaged(recipientId, pageable);
    }

    @GetMapping("/user/{recipientId}/unread")
    @PreAuthorize("hasRole('ADMIN') or #recipientId == authentication.principal")
    public List<NotificationResponse> getUnread(@PathVariable Long recipientId) {
        return notificationService.getUnreadByRecipient(recipientId);
    }

    @GetMapping("/user/{recipientId}/type")
    @PreAuthorize("hasRole('ADMIN') or #recipientId == authentication.principal")
    public List<NotificationResponse> getByType(
            @PathVariable Long recipientId,
            @RequestParam NotificationType type
    ) {
        return notificationService.getByType(recipientId, type);
    }

    @GetMapping("/{notificationId}")
    @PreAuthorize("isAuthenticated()")
    public NotificationResponse getById(@PathVariable Long notificationId) {
        return notificationService.getById(notificationId);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Page<NotificationResponse> getAll(Pageable pageable) {
        return notificationService.getAll(pageable);
    }

    @DeleteMapping("/{notificationId}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long notificationId) {
        notificationService.deleteNotification(notificationId);
    }
}