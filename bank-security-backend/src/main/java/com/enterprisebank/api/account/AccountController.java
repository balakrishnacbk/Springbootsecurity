package com.enterprisebank.api.account;

import com.enterprisebank.api.security.BankUserDetails;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/accounts")
@PreAuthorize("hasRole('CUSTOMER')")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    public List<AccountResponse> accounts(@AuthenticationPrincipal BankUserDetails principal) {
        return accountService.accounts(principal.id());
    }

    @GetMapping("/{accountId}/transactions")
    public List<TransactionResponse> transactions(@AuthenticationPrincipal BankUserDetails principal,
                                                  @PathVariable Long accountId) {
        return accountService.transactions(principal.id(), accountId);
    }

    @PostMapping("/{accountId}/deposit")
    public AccountResponse deposit(@AuthenticationPrincipal BankUserDetails principal, @PathVariable Long accountId,
                                   @Valid @RequestBody MoneyMovementRequest request) {
        return accountService.deposit(principal.id(), accountId, request);
    }

    @PostMapping("/{accountId}/withdraw")
    public AccountResponse withdraw(@AuthenticationPrincipal BankUserDetails principal, @PathVariable Long accountId,
                                    @Valid @RequestBody MoneyMovementRequest request) {
        return accountService.withdraw(principal.id(), accountId, request);
    }
}
