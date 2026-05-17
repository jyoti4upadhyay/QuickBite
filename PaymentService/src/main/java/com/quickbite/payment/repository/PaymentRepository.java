package com.quickbite.payment.repository;

import com.quickbite.payment.entity.Payment;
import com.quickbite.payment.entity.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByOrderId(Long orderId);

    List<Payment> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    List<Payment> findByPaymentStatusOrderByCreatedAtDesc(PaymentStatus status);

    Optional<Payment> findByGatewayTransactionId(String gatewayTransactionId);

    List<Payment> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime from, LocalDateTime to);

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.customerId = :customerId AND p.paymentStatus = 'PAID'")
    Double sumPaidAmountByCustomer(@Param("customerId") Long customerId);

    @Query("SELECT COUNT(p) FROM Payment p WHERE p.paymentStatus = :status")
    long countByStatus(@Param("status") PaymentStatus status);

    boolean existsByOrderId(Long orderId);
}
