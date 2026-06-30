package com.enterprisebank.api.account;

import java.math.BigDecimal;

public record AccountResponse(
        Long id,
        String accountNumber,
        AccountType type,
        BigDecimal balance
) {
    static AccountResponse from(BankAccount account) {
        return new AccountResponse(account.getId(), account.getAccountNumber(), account.getType(), account.getBalance());
    }
}
