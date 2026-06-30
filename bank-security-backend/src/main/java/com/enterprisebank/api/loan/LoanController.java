package com.enterprisebank.api.loan;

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
@RequestMapping("/loans")
public class LoanController {

    private final LoanApplicationRepository loanRepository;
    private final AppUserRepository userRepository;

    public LoanController(LoanApplicationRepository loanRepository, AppUserRepository userRepository) {
        this.loanRepository = loanRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<LoanApplicationResponse> myLoans(@AuthenticationPrincipal BankUserDetails principal) {
        return loanRepository.findByCustomerIdOrderByCreatedAtDesc(principal.id()).stream()
                .map(LoanApplicationResponse::from)
                .toList();
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public LoanApplicationResponse apply(@AuthenticationPrincipal BankUserDetails principal,
                                         @Valid @RequestBody LoanApplicationRequest request) {
        var customer = userRepository.getReferenceById(principal.id());
        var application = loanRepository.save(new LoanApplication(
                customer, request.amount(), request.termMonths(), request.purpose()));
        return LoanApplicationResponse.from(application);
    }

    @GetMapping("/review-queue")
    @PreAuthorize("hasAnyRole('ADMIN','SUPPORT')")
    public List<LoanApplicationResponse> reviewQueue() {
        return loanRepository.findAll().stream().map(LoanApplicationResponse::from).toList();
    }
}
