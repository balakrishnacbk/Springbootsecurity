package com.enterprisebank.api.account;

import com.enterprisebank.api.common.BusinessException;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {

    private final BankAccountRepository accountRepository;
    private final AccountTransactionRepository transactionRepository;

    public AccountService(BankAccountRepository accountRepository, AccountTransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> accounts(Long customerId) {
        return accountRepository.findByOwnerId(customerId).stream().map(AccountResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> transactions(Long customerId, Long accountId) {
        accountForCustomer(customerId, accountId);
        return transactionRepository.findTop20ByAccountIdOrderByCreatedAtDesc(accountId).stream()
                .map(TransactionResponse::from)
                .toList();
    }

    @Transactional
    public AccountResponse deposit(Long customerId, Long accountId, MoneyMovementRequest request) {
        BankAccount account = accountForCustomer(customerId, accountId);
        BigDecimal amount = request.amount();
        account.deposit(amount);
        transactionRepository.save(new AccountTransaction(
                account, TransactionType.DEPOSIT, amount, defaultDescription(request.description(), "Customer deposit")));
        return AccountResponse.from(account);
    }

    @Transactional
    public AccountResponse withdraw(Long customerId, Long accountId, MoneyMovementRequest request) {
        BankAccount account = accountForCustomer(customerId, accountId);
        BigDecimal amount = request.amount();
        if (account.getBalance().compareTo(amount) < 0) {
            throw new BusinessException(HttpStatus.CONFLICT, "Insufficient funds");
        }
        account.withdraw(amount);
        transactionRepository.save(new AccountTransaction(
                account, TransactionType.WITHDRAWAL, amount, defaultDescription(request.description(), "Customer withdrawal")));
        return AccountResponse.from(account);
    }

    private BankAccount accountForCustomer(Long customerId, Long accountId) {
        return accountRepository.findByIdAndOwnerId(accountId, customerId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Account not found"));
    }

    private String defaultDescription(String description, String fallback) {
        return description == null || description.isBlank() ? fallback : description.trim();
    }
}
