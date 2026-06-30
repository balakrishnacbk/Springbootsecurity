package com.enterprisebank.api.card;

import com.enterprisebank.api.loan.LoanStatus;
import java.time.Instant;

public record CardApplicationResponse(
        Long id,
        String requestedProduct,
        LoanStatus status,
        Instant createdAt
) {
    static CardApplicationResponse from(CardApplication application) {
        return new CardApplicationResponse(
                application.getId(),
                application.getRequestedProduct(),
                application.getStatus(),
                application.getCreatedAt());
    }
}
