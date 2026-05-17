package com.quickbite.payment.event;

import com.quickbite.payment.dto.request.RefundRequest;
import com.quickbite.payment.entity.PaymentStatus;
import com.quickbite.payment.repository.PaymentRepository;
import com.quickbite.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Listens on the order.cancelled queue.
 * Auto-triggers refund when order-service publishes a cancellation event.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OrderCancelledEventListener {

    private final PaymentService paymentService;
    private final PaymentRepository paymentRepository;

    @RabbitListener(queues = "${rabbitmq.queue.order-cancelled}")
    public void handleOrderCancelled(OrderCancelledEvent event) {
        log.info("Received ORDER_CANCELLED event for orderId={}", event.getOrderId());

        // Only refund if a completed payment exists
        paymentRepository.findByOrderId(event.getOrderId()).ifPresent(payment -> {
            if (payment.getPaymentStatus() == PaymentStatus.PAID ||
                payment.getPaymentStatus() == PaymentStatus.PENDING) {

                log.info("Auto-triggering refund for orderId={}", event.getOrderId());
                try {
                    RefundRequest refund = RefundRequest.builder()
                            .orderId(event.getOrderId())
                            .reason("Order cancelled — automatic refund")
                            .destination(RefundRequest.RefundDestination.WALLET)
                            .build();
                    paymentService.refundPayment(refund);
                    log.info("Auto-refund complete for orderId={}", event.getOrderId());
                } catch (Exception e) {
                    log.error("Auto-refund failed for orderId={}: {}", event.getOrderId(), e.getMessage());
                }
            }
        });
    }
}
