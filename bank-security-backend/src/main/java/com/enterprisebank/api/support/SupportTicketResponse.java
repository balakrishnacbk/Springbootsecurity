package com.enterprisebank.api.support;

import java.time.Instant;

public record SupportTicketResponse(
        Long id,
        String subject,
        String message,
        TicketStatus status,
        Instant createdAt
) {
    static SupportTicketResponse from(SupportTicket ticket) {
        return new SupportTicketResponse(
                ticket.getId(),
                ticket.getSubject(),
                ticket.getMessage(),
                ticket.getStatus(),
                ticket.getCreatedAt());
    }
}
