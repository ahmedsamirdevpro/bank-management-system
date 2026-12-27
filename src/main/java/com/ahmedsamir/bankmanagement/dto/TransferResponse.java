package com.ahmedsamir.bankmanagement.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.ahmedsamir.bankmanagement.entity.Transfer;

public record TransferResponse(
        Long id,
        Long fromAccountId,
        Long toAccountId,
        BigDecimal amount,
        Instant createdAt
) {

    public static TransferResponse from(Transfer transfer) {
        return new TransferResponse(
                transfer.getId(),
                transfer.getFromAccountId(),
                transfer.getToAccountId(),
                transfer.getAmount(),
                transfer.getCreatedAt()
        );
    }
}