package com.bancx.loanpaymentsystem.loan.dto;

import com.bancx.loanpaymentsystem.loan.model.LoanStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Loan details response")
public class LoanResponse {

    @Schema(description = "Unique identifier of the loan", example = "1")
    private Long loanId;

    @Schema(description = "Total loan amount", example = "10000.00")
    private BigDecimal loanAmount;

    @Schema(description = "Loan term in months", example = "12")
    private Integer term;

    @Schema(description = "Remaining balance to be paid", example = "5000.00")
    private BigDecimal remainingBalance;

    @Schema(description = "Current status of the loan", example = "ACTIVE")
    private LoanStatus status;
}
