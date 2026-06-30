package com.enterprisebank.api.card;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardApplicationRepository extends JpaRepository<CardApplication, Long> {
    List<CardApplication> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
}
