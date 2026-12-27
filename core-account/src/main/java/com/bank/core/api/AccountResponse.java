package com.bank.core.api;

import com.bank.core.domain.Account;
import com.bank.core.domain.AccountStatus;

import java.time.Instant;

public record AccountResponse(
        String accountNumber,
        String ownerName,
        long balance,
        AccountStatus status,
        Instant createdAt
) {

    public static AccountResponse from(Account account) {
        return new AccountResponse(
                account.getAccountNumber(),
                account.getOwnerName(),
                account.getBalance(),
                account.getStatus(),
                account.getCreatedAt()
        );
    }
}
