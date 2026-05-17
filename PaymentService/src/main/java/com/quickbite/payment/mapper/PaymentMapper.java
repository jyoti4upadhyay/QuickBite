package com.quickbite.payment.mapper;

import com.quickbite.payment.dto.response.PaymentResponse;
import com.quickbite.payment.dto.response.WalletResponse;
import com.quickbite.payment.dto.response.WalletStatementResponse;
import com.quickbite.payment.entity.Payment;
import com.quickbite.payment.entity.Wallet;
import com.quickbite.payment.entity.WalletStatement;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PaymentMapper {

    PaymentResponse toPaymentResponse(Payment payment);
    List<PaymentResponse> toPaymentResponseList(List<Payment> payments);

    WalletResponse toWalletResponse(Wallet wallet);

    @Mapping(target = "statementId", source = "statementId")
    WalletStatementResponse toStatementResponse(WalletStatement statement);
    List<WalletStatementResponse> toStatementResponseList(List<WalletStatement> statements);
}
