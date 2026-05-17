package com.quickbite.notification.event;

import com.quickbite.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Consumes payment events published by payment-service.
 *
 * Queues: quickbite.payment.success | quickbite.payment.refund
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventListener {

    private final NotificationService notificationService;

    @RabbitListener(queues = "${rabbitmq.queue.payment-success}")
    public void handlePaymentSuccess(PaymentEventMessage event) {
        log.info("[RabbitMQ] PAYMENT_SUCCESS received: paymentId={}, orderId={}",
                event.getPaymentId(), event.getOrderId());
        try {
            String amount = event.getAmount() != null ? event.getAmount().toPlainString() : "0";
            notificationService.sendPaymentNotification(
                    event.getCustomerId(),
                    event.getOrderId(),
                    event.getPaymentId(),
                    amount,
                    event.getPaymentMode() != null ? event.getPaymentMode() : "ONLINE",
                    "PAID"
            );
        } catch (Exception e) {
            log.error("Failed to process PAYMENT_SUCCESS event: {}", e.getMessage(), e);
        }
    }

    @RabbitListener(queues = "${rabbitmq.queue.payment-refund}")
    public void handlePaymentRefund(PaymentEventMessage event) {
        log.info("[RabbitMQ] PAYMENT_REFUND received: paymentId={}, orderId={}",
                event.getPaymentId(), event.getOrderId());
        try {
            String amount = event.getAmount() != null ? event.getAmount().toPlainString() : "0";
            notificationService.sendPaymentNotification(
                    event.getCustomerId(),
                    event.getOrderId(),
                    event.getPaymentId(),
                    amount,
                    event.getPaymentMode() != null ? event.getPaymentMode() : "WALLET",
                    "REFUNDED"
            );
        } catch (Exception e) {
            log.error("Failed to process PAYMENT_REFUND event: {}", e.getMessage(), e);
        }
    }
}