package com.enterprisebank.api.account;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {
    List<BankAccount> findByOwnerId(Long ownerId);

    Optional<BankAccount> findByIdAndOwnerId(Long id, Long ownerId);
}
