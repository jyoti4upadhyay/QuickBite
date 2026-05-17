package com.quickbite.payment.dto.response;

import com.quickbite.payment.entity.WalletStatement.TransactionType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class WalletStatementResponse {

    private Long statementId;
    private TransactionType transactionType;
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    private String description;
    private Long orderId;
    private Long paymentId;
    private LocalDateTime createdAt;
}