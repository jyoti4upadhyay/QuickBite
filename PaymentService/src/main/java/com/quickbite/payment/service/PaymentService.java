package com.quickbite.payment.service;

import com.quickbite.payment.dto.request.ProcessPaymentRequest;
import com.quickbite.payment.dto.request.RefundRequest;
import com.quickbite.payment.dto.request.WalletTopUpRequest;
import com.quickbite.payment.dto.response.PaymentResponse;
import com.quickbite.payment.dto.response.WalletResponse;
import com.quickbite.payment.dto.response.WalletStatementResponse;

import java.math.BigDecimal;
import java.util.List;

public interface PaymentService {

    // ── Payment operations ─────────────────────────────────────────────────
    PaymentResponse processPayment(ProcessPaymentRequest request);
    PaymentResponse getPaymentByOrderId(Long orderId);
    PaymentResponse getPaymentById(Long paymentId);
    List<PaymentResponse> getPaymentsByCustomer(Long customerId);
    List<PaymentResponse> getAllPayments();
    PaymentResponse refundPayment(RefundRequest request);
    PaymentResponse updatePaymentStatus(Long paymentId, String status);

    // ── Wallet operations ──────────────────────────────────────────────────
    WalletResponse getOrCreateWallet(Long customerId);
    WalletResponse getWalletByCustomer(Long customerId);
    BigDecimal getWalletBalance(Long customerId);
    WalletResponse topUpWallet(WalletTopUpRequest request);
    PaymentResponse payFromWallet(Long orderId, Long customerId, BigDecimal amount);
    List<WalletStatementResponse> getWalletStatements(Long customerId);
}
