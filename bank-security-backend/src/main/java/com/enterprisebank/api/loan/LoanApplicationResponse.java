package com.enterprisebank.api.loan;

import java.math.BigDecimal;
import java.time.Instant;

public record LoanApplicationResponse(
        Long id,
        BigDecimal amount,
        Integer termMonths,
        String purpose,
        LoanStatus status,
        Instant createdAt
) {
    static LoanApplicationResponse from(LoanApplication application) {
        return new LoanApplicationResponse(
                application.getId(),
                application.getAmount(),
                application.getTermMonths(),
                application.getPurpose(),
                application.getStatus(),
                application.getCreatedAt());
    }
}
