package com.quickbite.payment.controller;

import com.quickbite.payment.dto.request.*;
import com.quickbite.payment.dto.response.*;
import com.quickbite.payment.entity.PaymentMode;
import com.quickbite.payment.service.PaymentService;
import com.quickbite.payment.service.RazorpayGatewayService;
import com.razorpay.Order;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {

    private final PaymentService paymentService;
    private final RazorpayGatewayService razorpayGatewayService;

    @PostMapping("/payments/razorpay/order")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createRazorpayOrder(
            @Valid @RequestBody CreateRazorpayOrderRequest request) {

        Order order = razorpayGatewayService.createOrder(request.getOrderId(), request.getAmount());

        JSONObject json = order.toJson();

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Razorpay order created", Map.of(
                        "razorpayOrderId", json.optString("id"),
                        "amount", json.optInt("amount"),
                        "currency", json.optString("currency"),
                        "receipt", json.optString("receipt")
                )));
    }

    @PostMapping("/payments/razorpay/verify")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<PaymentResponse>> verifyRazorpayPayment(
            @Valid @RequestBody VerifyRazorpayPaymentRequest request,
            HttpServletRequest servletRequest) {

        razorpayGatewayService.verifyPaymentSignature(
                request.getRazorpayOrderId(),
                request.getRazorpayPaymentId(),
                request.getRazorpaySignature()
        );

        ProcessPaymentRequest processRequest = ProcessPaymentRequest.builder()
                .orderId(request.getOrderId())
                .customerId(getUserId(servletRequest))
                .amount(BigDecimal.ONE) // replace with order amount from OrderService in real flow
                .paymentMode(PaymentMode.UPI)
                .gatewayOrderId(request.getRazorpayOrderId())
                .gatewayTransactionId(request.getRazorpayPaymentId())
                .build();

        throw new IllegalStateException(
                "Verification successful, but amount must come from OrderService. " +
                        "For now use /payments/process with amount and gateway IDs."
        );
    }

    @PostMapping("/payments/process")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<ApiResponse<PaymentResponse>> processPayment(
            @Valid @RequestBody ProcessPaymentRequest request,
            HttpServletRequest servletRequest) {

        if (hasRole(servletRequest, "CUSTOMER")) {
            request.setCustomerId(getUserId(servletRequest));
        }

        log.info("POST /payments/process orderId={}, customerId={}, mode={}",
                request.getOrderId(), request.getCustomerId(), request.getPaymentMode());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Payment processed", paymentService.processPayment(request)));
    }

    @GetMapping("/payments/order/{orderId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentByOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(ApiResponse.success(paymentService.getPaymentByOrderId(orderId)));
    }

    @GetMapping("/payments/{paymentId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentById(@PathVariable Long paymentId) {
        return ResponseEntity.ok(ApiResponse.success(paymentService.getPaymentById(paymentId)));
    }

    @GetMapping("/payments/customer/{customerId}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('CUSTOMER') and #customerId == authentication.principal)")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getPaymentsByCustomer(
            @PathVariable Long customerId) {
        return ResponseEntity.ok(ApiResponse.success(paymentService.getPaymentsByCustomer(customerId)));
    }

    @GetMapping("/payments")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getAllPayments() {
        return ResponseEntity.ok(ApiResponse.success(paymentService.getAllPayments()));
    }

    @PostMapping("/payments/refund")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<ApiResponse<PaymentResponse>> refundPayment(
            @Valid @RequestBody RefundRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Refund processed", paymentService.refundPayment(request)));
    }

    @PatchMapping("/payments/{paymentId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PaymentResponse>> updatePaymentStatus(
            @PathVariable Long paymentId,
            @RequestParam String status) {
        return ResponseEntity.ok(ApiResponse.success(
                "Payment status updated",
                paymentService.updatePaymentStatus(paymentId, status)));
    }

    @GetMapping("/wallet/{customerId}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('CUSTOMER') and #customerId == authentication.principal)")
    public ResponseEntity<ApiResponse<WalletResponse>> getWallet(@PathVariable Long customerId) {
        return ResponseEntity.ok(ApiResponse.success(paymentService.getOrCreateWallet(customerId)));
    }

    @GetMapping("/wallet/{customerId}/balance")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('CUSTOMER') and #customerId == authentication.principal)")
    public ResponseEntity<ApiResponse<BigDecimal>> getWalletBalance(@PathVariable Long customerId) {
        return ResponseEntity.ok(ApiResponse.success(
                "Wallet balance", paymentService.getWalletBalance(customerId)));
    }

    @PostMapping("/wallet/topup")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<WalletResponse>> topUpWallet(
            @Valid @RequestBody WalletTopUpRequest request,
            HttpServletRequest servletRequest) {

        request.setCustomerId(getUserId(servletRequest));

        return ResponseEntity.ok(ApiResponse.success(
                "₹" + request.getAmount() + " added to wallet",
                paymentService.topUpWallet(request)
        ));
    }

    @GetMapping("/wallet/{customerId}/statements")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('CUSTOMER') and #customerId == authentication.principal)")
    public ResponseEntity<ApiResponse<List<WalletStatementResponse>>> getWalletStatements(
            @PathVariable Long customerId) {
        return ResponseEntity.ok(ApiResponse.success(paymentService.getWalletStatements(customerId)));
    }

    @PostMapping("/payments/razorpay/webhook")
    public ResponseEntity<String> razorpayWebhook(
            @RequestBody String payload,
            @RequestHeader(value = "X-Razorpay-Signature", required = false) String signature) {

        if (signature == null || !razorpayGatewayService.verifyWebhookSignature(payload, signature)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid signature");
        }

        log.info("Valid Razorpay webhook received: {}", payload);
        return ResponseEntity.ok("ok");
    }

    private Long getUserId(HttpServletRequest request) {
        Object userId = request.getAttribute("userId");

        if (userId == null) {
            throw new IllegalStateException("User ID missing from JWT token");
        }

        if (userId instanceof Long id) return id;
        if (userId instanceof Integer id) return id.longValue();

        return Long.valueOf(userId.toString());
    }

    private boolean hasRole(HttpServletRequest request, String expectedRole) {
        Object role = request.getAttribute("role");
        return role != null && role.toString().replace("ROLE_", "").equals(expectedRole);
    }
}