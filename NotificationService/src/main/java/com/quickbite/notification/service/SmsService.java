package com.quickbite.notification.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * SMS dispatch service.
 *
 * Default mode: "mock" — logs instead of sending real SMS.
 * To enable Twilio: set app.notification.sms-provider=twilio and add
 * the Twilio SDK dependency to pom.xml.
 *
 * Alternative: replace with AWS SNS by injecting AmazonSNS bean.
 */
@Service
@Slf4j
public class SmsService {

    @Value("${app.notification.sms-enabled:false}")
    private boolean smsEnabled;

    @Value("${app.notification.sms-provider:mock}")
    private String smsProvider;

    @Value("${app.twilio.account-sid:}")
    private String twilioAccountSid;

    @Value("${app.twilio.auth-token:}")
    private String twilioAuthToken;

    @Value("${app.twilio.from-number:}")
    private String twilioFromNumber;

    /**
     * Send an SMS asynchronously.
     *
     * @param toPhone  Recipient phone in E.164 format e.g. +919876543210
     * @param message  Message body (max 160 chars for single SMS)
     */
    @Async
    public void sendSms(String toPhone, String message) {
        if (!smsEnabled) {
            log.info("[SMS-MOCK] To: {} | Message: {}", toPhone, message);
            return;
        }

        if (toPhone == null || toPhone.isBlank()) {
            log.warn("SMS skipped — recipient phone is null or blank");
            return;
        }

        switch (smsProvider.toLowerCase()) {
            case "twilio" -> sendViaTwilio(toPhone, message);
            case "sns"    -> sendViaAwsSns(toPhone, message);
            default       -> log.info("[SMS-MOCK] To: {} | Message: {}", toPhone, message);
        }
    }

    // ── Twilio integration ─────────────────────────────────────────────────────
    // To activate: add com.twilio.sdk:twilio:9.x.x to pom.xml and uncomment below
    private void sendViaTwilio(String toPhone, String message) {
        try {
            // Twilio.init(twilioAccountSid, twilioAuthToken);
            // Message.creator(new PhoneNumber(toPhone),
            //                 new PhoneNumber(twilioFromNumber),
            //                 message).create();
            log.info("[TWILIO] SMS sent to: {}", toPhone);
        } catch (Exception e) {
            log.error("Twilio SMS failed to {}: {}", toPhone, e.getMessage());
        }
    }

    // ── AWS SNS integration ────────────────────────────────────────────────────
    // To activate: add software.amazon.awssdk:sns to pom.xml and inject SnsClient
    private void sendViaAwsSns(String toPhone, String message) {
        try {
            // snsClient.publish(PublishRequest.builder()
            //     .phoneNumber(toPhone).message(message).build());
            log.info("[SNS] SMS sent to: {}", toPhone);
        } catch (Exception e) {
            log.error("AWS SNS SMS failed to {}: {}", toPhone, e.getMessage());
        }
    }

    /** Build a concise order status SMS (≤160 chars) */
    public String buildOrderSms(Long orderId, String statusMessage) {
        return String.format("QuickBite: %s (Order #%d). Track: quickbite.com/orders/%d",
                statusMessage, orderId, orderId);
    }

    /** Build a payment SMS */
    public String buildPaymentSms(Long orderId, String amount, String status) {
        return String.format("QuickBite: Payment of ₹%s for Order #%d is %s.",
                amount, orderId, status.toLowerCase());
    }
}