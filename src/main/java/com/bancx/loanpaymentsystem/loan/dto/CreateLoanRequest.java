package com.bancx.loanpaymentsystem.loan.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request to create a new loan")
public class CreateLoanRequest {

    @NotNull(message = "Loan amount is required")
    @Positive(message = "Loan amount must be positive")
    @Schema(description = "Total amount of the loan", example = "10000.00", required = true)
    private BigDecimal loanAmount;

    @NotNull(message = "Term is required")
    @Positive(message = "Term must be positive")
    @Schema(description = "Duration of the loan in months", example = "12", required = true)
    private Integer term;
}
