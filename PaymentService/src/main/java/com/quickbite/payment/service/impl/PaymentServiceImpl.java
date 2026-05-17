package com.quickbite.payment.service.impl;

import com.quickbite.payment.dto.request.ProcessPaymentRequest;
import com.quickbite.payment.dto.request.RefundRequest;
import com.quickbite.payment.dto.request.WalletTopUpRequest;
import com.quickbite.payment.dto.response.PaymentResponse;
import com.quickbite.payment.dto.response.WalletResponse;
import com.quickbite.payment.dto.response.WalletStatementResponse;
import com.quickbite.payment.entity.*;
import com.quickbite.payment.entity.WalletStatement.TransactionType;
import com.quickbite.payment.exception.PaymentException;
import com.quickbite.payment.exception.ResourceNotFoundException;
import com.quickbite.payment.mapper.PaymentMapper;
import com.quickbite.payment.repository.PaymentRepository;
import com.quickbite.payment.repository.WalletRepository;
import com.quickbite.payment.repository.WalletStatementRepository;
import com.quickbite.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final WalletRepository walletRepository;
    private final WalletStatementRepository statementRepository;
    private final PaymentMapper paymentMapper;

    // ═══════════════════════════════════════════════════════════════════
    //  PROCESS PAYMENT
    // ═══════════════════════════════════════════════════════════════════

    @Override
    public PaymentResponse processPayment(ProcessPaymentRequest request) {
        log.info("Processing {} payment of ₹{} for orderId={}",
                request.getPaymentMode(), request.getAmount(), request.getOrderId());

        // Idempotency — reject duplicate payment for same order
        if (paymentRepository.existsByOrderId(request.getOrderId())) {
            throw new PaymentException("Payment already exists for orderId: " + request.getOrderId());
        }

        Payment payment = Payment.builder()
                .orderId(request.getOrderId())
                .customerId(request.getCustomerId())
                .amount(request.getAmount())
                .paymentMode(request.getPaymentMode())
                .currency("INR")
                .build();

        switch (request.getPaymentMode()) {
            case COD -> payment = processCOD(payment);
            case WALLET -> payment = processWalletPayment(payment, request);
            case CARD, UPI -> payment = processGatewayPayment(payment, request);
        }

        Payment saved = paymentRepository.save(payment);
        log.info("Payment {} processed — status={}", saved.getPaymentId(), saved.getPaymentStatus());
        return paymentMapper.toPaymentResponse(saved);
    }

    // ─── COD: status stays PENDING until delivery ─────────────────────────
    private Payment processCOD(Payment payment) {
        payment.setPaymentStatus(PaymentStatus.PENDING);
        payment.setGatewayTransactionId("COD-" + payment.getOrderId());
        return payment;
    }

    // ─── Wallet: debit balance atomically ─────────────────────────────────
    private Payment processWalletPayment(Payment payment, ProcessPaymentRequest request) {
        Wallet wallet = getOrCreateWalletEntity(request.getCustomerId());

        if (!wallet.hasSufficientBalance(request.getAmount())) {
            payment.setPaymentStatus(PaymentStatus.FAILED);
            payment.setFailureReason("Insufficient wallet balance. Available: ₹" + wallet.getBalance());
            return payment;
        }

        wallet.debit(request.getAmount());
        walletRepository.save(wallet);

        // Record wallet debit statement
        appendStatement(wallet, TransactionType.DEBIT, request.getAmount(),
                "Order #" + request.getOrderId() + " payment", request.getOrderId(), null);

        payment.setPaymentStatus(PaymentStatus.PAID);
        payment.setPaidAt(LocalDateTime.now());
        payment.setGatewayTransactionId("WALLET-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        return payment;
    }

    // ─── Card/UPI: verify gateway transaction then mark PAID ─────────────
    private Payment processGatewayPayment(Payment payment, ProcessPaymentRequest request) {
        if (request.getGatewayTransactionId() == null || request.getGatewayTransactionId().isBlank()) {
            payment.setPaymentStatus(PaymentStatus.FAILED);
            payment.setFailureReason("Gateway transaction ID is required for CARD/UPI payments");
            return payment;
        }

        if (request.getGatewayOrderId() == null || request.getGatewayOrderId().isBlank()) {
            payment.setPaymentStatus(PaymentStatus.FAILED);
            payment.setFailureReason("Gateway order ID is required for CARD/UPI payments");
            return payment;
        }

        payment.setGatewayTransactionId(request.getGatewayTransactionId());
        payment.setGatewayOrderId(request.getGatewayOrderId());
        payment.setPaymentStatus(PaymentStatus.PAID);
        payment.setPaidAt(LocalDateTime.now());
        return payment;
    }
    // ═══════════════════════════════════════════════════════════════════
    //  GET PAYMENTS
    // ═══════════════════════════════════════════════════════════════════

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByOrderId(Long orderId) {
        return paymentMapper.toPaymentResponse(
                paymentRepository.findByOrderId(orderId)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Payment not found for orderId: " + orderId)));
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(Long paymentId) {
        return paymentMapper.toPaymentResponse(findPaymentById(paymentId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsByCustomer(Long customerId) {
        return paymentMapper.toPaymentResponseList(
                paymentRepository.findByCustomerIdOrderByCreatedAtDesc(customerId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> getAllPayments() {
        return paymentMapper.toPaymentResponseList(paymentRepository.findAll());
    }

    // ═══════════════════════════════════════════════════════════════════
    //  REFUND
    // ═══════════════════════════════════════════════════════════════════

    @Override
    public PaymentResponse refundPayment(RefundRequest request) {
        log.info("Processing refund for orderId={}, destination={}",
                request.getOrderId(), request.getDestination());

        Payment payment = paymentRepository.findByOrderId(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment not found for orderId: " + request.getOrderId()));

        if (payment.getPaymentStatus() == PaymentStatus.REFUNDED) {
            throw new PaymentException("Payment for orderId=" + request.getOrderId() + " is already refunded");
        }
        if (payment.getPaymentStatus() != PaymentStatus.PAID &&
            payment.getPaymentStatus() != PaymentStatus.PENDING) {
            throw new PaymentException("Cannot refund payment in status: " + payment.getPaymentStatus());
        }

        BigDecimal refundAmt = (request.getRefundAmount() != null)
                ? request.getRefundAmount() : payment.getAmount();

        if (refundAmt.compareTo(payment.getAmount()) > 0) {
            throw new PaymentException("Refund amount ₹" + refundAmt +
                    " exceeds original payment ₹" + payment.getAmount());
        }

        // Credit to wallet (fast path) or simulate gateway refund
        if (request.getDestination() == RefundRequest.RefundDestination.WALLET ||
            payment.getPaymentMode() == PaymentMode.WALLET ||
            payment.getPaymentMode() == PaymentMode.COD) {

            creditRefundToWallet(payment.getCustomerId(), refundAmt,
                    payment.getOrderId(), payment.getPaymentId());
        }

        // Generate refund transaction ID
        String refundTxId = "REFUND-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        payment.setRefundTransactionId(refundTxId);
        payment.setRefundAmount(refundAmt);
        payment.setPaymentStatus(refundAmt.compareTo(payment.getAmount()) == 0
                ? PaymentStatus.REFUNDED : PaymentStatus.PARTIALLY_REFUNDED);
        payment.setRefundedAt(LocalDateTime.now());

        Payment saved = paymentRepository.save(payment);
        log.info("Refund {} processed for orderId={}, amount=₹{}",
                refundTxId, request.getOrderId(), refundAmt);
        return paymentMapper.toPaymentResponse(saved);
    }

    // ─── Credit refund amount back to customer wallet ─────────────────────
    private void creditRefundToWallet(Long customerId, BigDecimal amount,
                                       Long orderId, Long paymentId) {
        Wallet wallet = getOrCreateWalletEntity(customerId);
        wallet.credit(amount);
        walletRepository.save(wallet);
        appendStatement(wallet, TransactionType.CREDIT, amount,
                "Refund for order #" + orderId, orderId, paymentId);
    }

    // ═══════════════════════════════════════════════════════════════════
    //  UPDATE PAYMENT STATUS (internal/admin use)
    // ═══════════════════════════════════════════════════════════════════

    @Override
    public PaymentResponse updatePaymentStatus(Long paymentId, String status) {
        Payment payment = findPaymentById(paymentId);
        try {
            payment.setPaymentStatus(PaymentStatus.valueOf(status.toUpperCase()));
            if (payment.getPaymentStatus() == PaymentStatus.PAID) {
                payment.setPaidAt(LocalDateTime.now());
            }
        } catch (IllegalArgumentException e) {
            throw new PaymentException("Invalid payment status: " + status);
        }
        return paymentMapper.toPaymentResponse(paymentRepository.save(payment));
    }

    // ═══════════════════════════════════════════════════════════════════
    //  WALLET OPERATIONS
    // ═══════════════════════════════════════════════════════════════════

    @Override
    public WalletResponse getOrCreateWallet(Long customerId) {
        return paymentMapper.toWalletResponse(getOrCreateWalletEntity(customerId));
    }

    @Override
    @Transactional(readOnly = true)
    public WalletResponse getWalletByCustomer(Long customerId) {
        Wallet wallet = walletRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Wallet not found for customerId: " + customerId));
        return paymentMapper.toWalletResponse(wallet);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getWalletBalance(Long customerId) {
        return walletRepository.findByCustomerId(customerId)
                .map(Wallet::getBalance)
                .orElse(BigDecimal.ZERO);
    }

    @Override
    public WalletResponse topUpWallet(WalletTopUpRequest request) {
        log.info("Top-up ₹{} for customerId={}", request.getAmount(), request.getCustomerId());

        Wallet wallet = getOrCreateWalletEntity(request.getCustomerId());
        wallet.credit(request.getAmount());
        walletRepository.save(wallet);

        String desc = request.getDescription() != null
                ? request.getDescription() : "Wallet top-up";
        appendStatement(wallet, TransactionType.CREDIT, request.getAmount(),
                desc, null, null);

        log.info("Wallet top-up complete. New balance: ₹{}", wallet.getBalance());
        return paymentMapper.toWalletResponse(wallet);
    }

    @Override
    public PaymentResponse payFromWallet(Long orderId, Long customerId, BigDecimal amount) {
        ProcessPaymentRequest req = ProcessPaymentRequest.builder()
                .orderId(orderId)
                .customerId(customerId)
                .amount(amount)
                .paymentMode(PaymentMode.WALLET)
                .build();
        return processPayment(req);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WalletStatementResponse> getWalletStatements(Long customerId) {
        return paymentMapper.toStatementResponseList(
                statementRepository.findByWalletCustomerIdOrderByCreatedAtDesc(customerId));
    }

    // ═══════════════════════════════════════════════════════════════════
    //  Private helpers
    // ═══════════════════════════════════════════════════════════════════

    private Wallet getOrCreateWalletEntity(Long customerId) {
        return walletRepository.findByCustomerId(customerId)
                .orElseGet(() -> {
                    log.info("Creating new wallet for customerId={}", customerId);
                    Wallet newWallet = Wallet.builder().customerId(customerId).build();
                    return walletRepository.save(newWallet);
                });
    }

    private void appendStatement(Wallet wallet, TransactionType type,
                                  BigDecimal amount, String description,
                                  Long orderId, Long paymentId) {
        WalletStatement stmt = WalletStatement.builder()
                .wallet(wallet)
                .transactionType(type)
                .amount(amount)
                .balanceAfter(wallet.getBalance())
                .description(description)
                .orderId(orderId)
                .paymentId(paymentId)
                .build();
        statementRepository.save(stmt);
    }

    private Payment findPaymentById(Long paymentId) {
        return paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment not found with ID: " + paymentId));
    }
}
