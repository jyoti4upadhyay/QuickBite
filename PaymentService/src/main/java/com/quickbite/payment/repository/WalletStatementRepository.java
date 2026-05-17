package com.quickbite.payment.repository;

import com.quickbite.payment.entity.WalletStatement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WalletStatementRepository extends JpaRepository<WalletStatement, Long> {

    List<WalletStatement> findByWalletWalletIdOrderByCreatedAtDesc(Long walletId);

    Page<WalletStatement> findByWalletWalletId(Long walletId, Pageable pageable);

    List<WalletStatement> findByWalletCustomerIdOrderByCreatedAtDesc(Long customerId);

    List<WalletStatement> findByOrderIdOrderByCreatedAtDesc(Long orderId);
}
