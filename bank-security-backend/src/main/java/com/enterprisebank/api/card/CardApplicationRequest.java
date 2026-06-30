package com.enterprisebank.api.card;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CardApplicationRequest(
        @NotBlank @Size(max = 80) String requestedProduct
) {
}
