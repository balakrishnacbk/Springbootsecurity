package com.enterprisebank.api.account;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountTransactionRepository extends JpaRepository<AccountTransaction, Long> {
    List<AccountTransaction> findTop20ByAccountIdOrderByCreatedAtDesc(Long accountId);
}
