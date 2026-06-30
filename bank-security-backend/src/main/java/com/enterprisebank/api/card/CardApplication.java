package com.enterprisebank.api.card;

import com.enterprisebank.api.loan.LoanStatus;
import com.enterprisebank.api.user.AppUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "card_applications")
public class CardApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id")
    private AppUser customer;

    @Column(nullable = false, length = 80)
    private String requestedProduct;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LoanStatus status = LoanStatus.SUBMITTED;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected CardApplication() {
    }

    public CardApplication(AppUser customer, String requestedProduct) {
        this.customer = customer;
        this.requestedProduct = requestedProduct;
    }

    public Long getId() {
        return id;
    }

    public String getRequestedProduct() {
        return requestedProduct;
    }

    public LoanStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
