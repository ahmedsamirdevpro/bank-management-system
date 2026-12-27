package com.ahmedsamir.bankmanagement.dto;

import java.math.BigDecimal;

import com.ahmedsamir.bankmanagement.entity.Account;
import com.ahmedsamir.bankmanagement.entity.AccountStatus;

public record AccountResponse(
        Long id,
        String owner,
        String accountNumber,
        BigDecimal balance,
        AccountStatus status,
        Long version
) {

    public static AccountResponse from(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getOwner(),
                account.getAccountNumber(),
                account.getBalance(),
                account.getStatus(),
                account.getVersion()
        );
    }
}