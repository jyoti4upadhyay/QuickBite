package com.quickbite.payment.repository;

import com.quickbite.payment.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WalletRepository extends JpaRepository<Wallet, Long> {

    Optional<Wallet> findByCustomerId(Long customerId);

    boolean existsByCustomerId(Long customerId);

    @Query("SELECT w.balance FROM Wallet w WHERE w.customerId = :customerId")
    java.math.BigDecimal findBalanceByCustomerId(@Param("customerId") Long customerId);
}
