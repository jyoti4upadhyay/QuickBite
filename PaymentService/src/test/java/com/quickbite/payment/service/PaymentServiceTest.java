package com.quickbite.payment.service;

import com.quickbite.payment.dto.request.ProcessPaymentRequest;
import com.quickbite.payment.dto.response.PaymentResponse;
import com.quickbite.payment.entity.Payment;
import com.quickbite.payment.entity.PaymentMode;
import com.quickbite.payment.entity.PaymentStatus;
import com.quickbite.payment.mapper.PaymentMapper;
import com.quickbite.payment.repository.PaymentRepository;
import com.quickbite.payment.repository.WalletRepository;
import com.quickbite.payment.repository.WalletStatementRepository;
import com.quickbite.payment.service.impl.PaymentServiceImpl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private WalletStatementRepository statementRepository;

    @Mock
    private PaymentMapper paymentMapper;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    @Test
    void processPayment_ShouldProcessCodPaymentSuccessfully() {

        ProcessPaymentRequest request = ProcessPaymentRequest.builder()
                .orderId(1L)
                .customerId(10L)
                .amount(BigDecimal.valueOf(500))
                .paymentMode(PaymentMode.COD)
                .build();

        Payment savedPayment = Payment.builder()
                .paymentId(100L)
                .orderId(1L)
                .customerId(10L)
                .amount(BigDecimal.valueOf(500))
                .paymentMode(PaymentMode.COD)
                .paymentStatus(PaymentStatus.PENDING)
                .gatewayTransactionId("COD-1")
                .currency("INR")
                .build();

        PaymentResponse response = PaymentResponse.builder()
                .paymentId(100L)
                .orderId(1L)
                .customerId(10L)
                .amount(BigDecimal.valueOf(500))
                .paymentMode(PaymentMode.COD)
                .paymentStatus(PaymentStatus.PENDING)
                .gatewayTransactionId("COD-1")
                .currency("INR")
                .build();

        when(paymentRepository.existsByOrderId(1L))
                .thenReturn(false);

        when(paymentRepository.save(any(Payment.class)))
                .thenReturn(savedPayment);

        when(paymentMapper.toPaymentResponse(savedPayment))
                .thenReturn(response);

        PaymentResponse result = paymentService.processPayment(request);

        assertNotNull(result);
        assertEquals(100L, result.getPaymentId());
        assertEquals(PaymentStatus.PENDING, result.getPaymentStatus());
        assertEquals(PaymentMode.COD, result.getPaymentMode());

        verify(paymentRepository, times(1)).save(any(Payment.class));
    }

    @Test
    void processPayment_ShouldProcessUpiPaymentSuccessfully() {

        ProcessPaymentRequest request = ProcessPaymentRequest.builder()
                .orderId(2L)
                .customerId(10L)
                .amount(BigDecimal.valueOf(700))
                .paymentMode(PaymentMode.UPI)
                .gatewayTransactionId("TXN123")
                .gatewayOrderId("ORDER123")
                .build();

        Payment savedPayment = Payment.builder()
                .paymentId(101L)
                .orderId(2L)
                .customerId(10L)
                .amount(BigDecimal.valueOf(700))
                .paymentMode(PaymentMode.UPI)
                .paymentStatus(PaymentStatus.PAID)
                .gatewayTransactionId("TXN123")
                .gatewayOrderId("ORDER123")
                .currency("INR")
                .build();

        PaymentResponse response = PaymentResponse.builder()
                .paymentId(101L)
                .orderId(2L)
                .customerId(10L)
                .amount(BigDecimal.valueOf(700))
                .paymentMode(PaymentMode.UPI)
                .paymentStatus(PaymentStatus.PAID)
                .gatewayTransactionId("TXN123")
                .gatewayOrderId("ORDER123")
                .currency("INR")
                .build();

        when(paymentRepository.existsByOrderId(2L))
                .thenReturn(false);

        when(paymentRepository.save(any(Payment.class)))
                .thenReturn(savedPayment);

        when(paymentMapper.toPaymentResponse(savedPayment))
                .thenReturn(response);

        PaymentResponse result = paymentService.processPayment(request);

        assertNotNull(result);
        assertEquals(101L, result.getPaymentId());
        assertEquals(PaymentStatus.PAID, result.getPaymentStatus());
        assertEquals("TXN123", result.getGatewayTransactionId());

        verify(paymentRepository, times(1)).save(any(Payment.class));
    }

    @Test
    void processPayment_ShouldFailUpiPayment_WhenGatewayTransactionIdMissing() {

        ProcessPaymentRequest request = ProcessPaymentRequest.builder()
                .orderId(3L)
                .customerId(10L)
                .amount(BigDecimal.valueOf(700))
                .paymentMode(PaymentMode.UPI)
                .gatewayOrderId("ORDER123")
                .build();

        Payment failedPayment = Payment.builder()
                .paymentId(102L)
                .orderId(3L)
                .customerId(10L)
                .amount(BigDecimal.valueOf(700))
                .paymentMode(PaymentMode.UPI)
                .paymentStatus(PaymentStatus.FAILED)
                .failureReason("Gateway transaction ID is required for CARD/UPI payments")
                .currency("INR")
                .build();

        PaymentResponse response = PaymentResponse.builder()
                .paymentId(102L)
                .orderId(3L)
                .customerId(10L)
                .amount(BigDecimal.valueOf(700))
                .paymentMode(PaymentMode.UPI)
                .paymentStatus(PaymentStatus.FAILED)
                .failureReason("Gateway transaction ID is required for CARD/UPI payments")
                .currency("INR")
                .build();

        when(paymentRepository.existsByOrderId(3L))
                .thenReturn(false);

        when(paymentRepository.save(any(Payment.class)))
                .thenReturn(failedPayment);

        when(paymentMapper.toPaymentResponse(failedPayment))
                .thenReturn(response);

        PaymentResponse result = paymentService.processPayment(request);

        assertNotNull(result);
        assertEquals(PaymentStatus.FAILED, result.getPaymentStatus());
        assertNotNull(result.getFailureReason());

        verify(paymentRepository, times(1)).save(any(Payment.class));
    }

    @Test
    void getPaymentById_ShouldReturnPayment_WhenPaymentExists() {

        Payment payment = Payment.builder()
                .paymentId(100L)
                .orderId(1L)
                .customerId(10L)
                .amount(BigDecimal.valueOf(500))
                .paymentMode(PaymentMode.COD)
                .paymentStatus(PaymentStatus.PENDING)
                .build();

        PaymentResponse response = PaymentResponse.builder()
                .paymentId(100L)
                .orderId(1L)
                .customerId(10L)
                .amount(BigDecimal.valueOf(500))
                .paymentMode(PaymentMode.COD)
                .paymentStatus(PaymentStatus.PENDING)
                .build();

        when(paymentRepository.findById(100L))
                .thenReturn(Optional.of(payment));

        when(paymentMapper.toPaymentResponse(payment))
                .thenReturn(response);

        PaymentResponse result = paymentService.getPaymentById(100L);

        assertNotNull(result);
        assertEquals(100L, result.getPaymentId());
        assertEquals(PaymentStatus.PENDING, result.getPaymentStatus());
    }

    @Test
    void getPaymentByOrderId_ShouldReturnPayment_WhenPaymentExists() {

        Payment payment = Payment.builder()
                .paymentId(100L)
                .orderId(1L)
                .customerId(10L)
                .amount(BigDecimal.valueOf(500))
                .paymentMode(PaymentMode.COD)
                .paymentStatus(PaymentStatus.PENDING)
                .build();

        PaymentResponse response = PaymentResponse.builder()
                .paymentId(100L)
                .orderId(1L)
                .customerId(10L)
                .amount(BigDecimal.valueOf(500))
                .paymentMode(PaymentMode.COD)
                .paymentStatus(PaymentStatus.PENDING)
                .build();

        when(paymentRepository.findByOrderId(1L))
                .thenReturn(Optional.of(payment));

        when(paymentMapper.toPaymentResponse(payment))
                .thenReturn(response);

        PaymentResponse result = paymentService.getPaymentByOrderId(1L);

        assertNotNull(result);
        assertEquals(1L, result.getOrderId());
        assertEquals(100L, result.getPaymentId());
    }

    @Test
    void updatePaymentStatus_ShouldUpdatePaymentStatusSuccessfully() {

        Payment payment = Payment.builder()
                .paymentId(100L)
                .orderId(1L)
                .customerId(10L)
                .amount(BigDecimal.valueOf(500))
                .paymentMode(PaymentMode.COD)
                .paymentStatus(PaymentStatus.PENDING)
                .build();

        Payment updatedPayment = Payment.builder()
                .paymentId(100L)
                .orderId(1L)
                .customerId(10L)
                .amount(BigDecimal.valueOf(500))
                .paymentMode(PaymentMode.COD)
                .paymentStatus(PaymentStatus.PAID)
                .build();

        PaymentResponse response = PaymentResponse.builder()
                .paymentId(100L)
                .orderId(1L)
                .customerId(10L)
                .amount(BigDecimal.valueOf(500))
                .paymentMode(PaymentMode.COD)
                .paymentStatus(PaymentStatus.PAID)
                .build();

        when(paymentRepository.findById(100L))
                .thenReturn(Optional.of(payment));

        when(paymentRepository.save(payment))
                .thenReturn(updatedPayment);

        when(paymentMapper.toPaymentResponse(updatedPayment))
                .thenReturn(response);

        PaymentResponse result = paymentService.updatePaymentStatus(100L, "PAID");

        assertNotNull(result);
        assertEquals(PaymentStatus.PAID, result.getPaymentStatus());

        verify(paymentRepository, times(1)).save(payment);
    }
}