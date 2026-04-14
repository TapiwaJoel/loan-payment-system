package com.bancx.loanpaymentsystem.payment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Payment processing response")
public class PaymentResponse {

    @Schema(description = "Unique identifier of the payment", example = "1")
    private Long paymentId;

    @Schema(description = "ID of the loan this payment is for", example = "1")
    private Long loanId;

    @Schema(description = "Amount that was paid", example = "5000.00")
    private BigDecimal paymentAmount;

    @Schema(description = "Date and time when payment was processed", example = "2025-04-14T10:30:00")
    private LocalDateTime paymentDate;

    @Schema(description = "Remaining balance on the loan after this payment", example = "5000.00")
    private BigDecimal remainingLoanBalance;

    @Schema(description = "Current status of the loan after payment", example = "ACTIVE")
    private String loanStatus;
}
