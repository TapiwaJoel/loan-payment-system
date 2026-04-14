package com.bancx.loanpaymentsystem.payment.dto;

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
@Schema(description = "Request to process a payment for a loan")
public class CreatePaymentRequest {

    @NotNull(message = "Loan ID is required")
    @Schema(description = "ID of the loan to make payment for", example = "1", required = true)
    private Long loanId;

    @NotNull(message = "Payment amount is required")
    @Positive(message = "Payment amount must be positive")
    @Schema(description = "Amount to be paid towards the loan", example = "5000.00", required = true)
    private BigDecimal paymentAmount;
}
