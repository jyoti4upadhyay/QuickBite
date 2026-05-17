package com.quickbite.notification.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Thin wrapper around JavaMailSender.
 *
 * Email is sent asynchronously so it never blocks the RabbitMQ listener thread.
 * In dev, set app.notification.email-enabled=false to skip actual sending.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.notification.email-enabled:false}")
    private boolean emailEnabled;

    @Value("${app.notification.from-email:noreply@quickbite.com}")
    private String fromEmail;

    @Value("${app.notification.from-name:QuickBite}")
    private String fromName;

    /**
     * Send a plain-text email asynchronously.
     *
     * @param toEmail   Recipient email address
     * @param subject   Email subject line
     * @param body      Plain text body
     */
    @Async
    public void sendEmail(String toEmail, String subject, String body) {
        if (!emailEnabled) {
            log.info("[EMAIL-MOCK] To: {} | Subject: {} | Body: {}", toEmail, subject, body);
            return;
        }

        if (toEmail == null || toEmail.isBlank()) {
            log.warn("Email skipped — recipient email is null or blank");
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromName + " <" + fromEmail + ">");
            message.setTo(toEmail);
            message.setSubject("[QuickBite] " + subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Email sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", toEmail, e.getMessage());
        }
    }

    /**
     * Build a standard order update email body.
     */
    public String buildOrderEmailBody(Long orderId, String statusMessage) {
        return String.format("""
                Hi there,

                %s

                Order ID: #%d

                Track your order at: https://quickbite.com/orders/%d

                Thank you for choosing QuickBite!

                — The QuickBite Team
                """, statusMessage, orderId, orderId);
    }

    /**
     * Build a standard payment email body.
     */
    public String buildPaymentEmailBody(Long orderId, String amount, String mode, String status) {
        return String.format("""
                Hi there,

                Your payment of ₹%s via %s for Order #%d has been %s.

                View your receipt at: https://quickbite.com/payments/order/%d

                Thank you for choosing QuickBite!

                — The QuickBite Team
                """, amount, mode, orderId, status.toLowerCase(), orderId);
    }
}