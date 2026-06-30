package com.enterprisebank.api.card;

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
@RequestMapping("/credit-cards")
@PreAuthorize("hasRole('CUSTOMER')")
public class CardController {

    private final CardApplicationRepository cardRepository;
    private final AppUserRepository userRepository;

    public CardController(CardApplicationRepository cardRepository, AppUserRepository userRepository) {
        this.cardRepository = cardRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<CardApplicationResponse> myCards(@AuthenticationPrincipal BankUserDetails principal) {
        return cardRepository.findByCustomerIdOrderByCreatedAtDesc(principal.id()).stream()
                .map(CardApplicationResponse::from)
                .toList();
    }

    @PostMapping
    public CardApplicationResponse apply(@AuthenticationPrincipal BankUserDetails principal,
                                         @Valid @RequestBody CardApplicationRequest request) {
        var customer = userRepository.getReferenceById(principal.id());
        return CardApplicationResponse.from(
                cardRepository.save(new CardApplication(customer, request.requestedProduct())));
    }
}
