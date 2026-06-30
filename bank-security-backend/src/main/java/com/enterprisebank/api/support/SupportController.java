package com.enterprisebank.api.support;

import com.enterprisebank.api.security.BankUserDetails;
import com.enterprisebank.api.user.AppUserRepository;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/support")
public class SupportController {

    private final SupportTicketRepository ticketRepository;
    private final AppUserRepository userRepository;

    public SupportController(SupportTicketRepository ticketRepository, AppUserRepository userRepository) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/tickets")
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<SupportTicketResponse> myTickets(@AuthenticationPrincipal BankUserDetails principal) {
        return ticketRepository.findByCustomerIdOrderByCreatedAtDesc(principal.id()).stream()
                .map(SupportTicketResponse::from)
                .toList();
    }

    @PostMapping("/tickets")
    @PreAuthorize("hasRole('CUSTOMER')")
    public SupportTicketResponse create(@AuthenticationPrincipal BankUserDetails principal,
                                        @Valid @RequestBody SupportTicketRequest request) {
        var customer = userRepository.getReferenceById(principal.id());
        return SupportTicketResponse.from(
                ticketRepository.save(new SupportTicket(customer, request.subject(), request.message())));
    }

    @GetMapping("/tickets/queue")
    @PreAuthorize("hasAnyRole('SUPPORT','ADMIN')")
    public List<SupportTicketResponse> queue() {
        return ticketRepository.findAll().stream().map(SupportTicketResponse::from).toList();
    }
}
