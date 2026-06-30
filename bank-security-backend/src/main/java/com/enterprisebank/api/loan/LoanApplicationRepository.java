package com.enterprisebank.api.loan;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {
    List<LoanApplication> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
}
