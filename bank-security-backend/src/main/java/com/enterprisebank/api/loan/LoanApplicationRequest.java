package com.enterprisebank.api.loan;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record LoanApplicationRequest(
        @NotNull @DecimalMin("1000.00") BigDecimal amount,
        @NotNull @Min(6) @Max(360) Integer termMonths,
        @NotBlank @Size(max = 120) String purpose
) {
}
