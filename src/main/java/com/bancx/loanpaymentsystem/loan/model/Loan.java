package com.bancx.loanpaymentsystem.loan.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "loans")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long loanId;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal loanAmount;

    @Column(nullable = false)
    private Integer term;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal remainingBalance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LoanStatus status;

    /**
     * Note: This entity does not have a @OneToMany collection of Payment entities.
     * <p>
     * Design Decision: We intentionally avoid bidirectional relationships to keep
     * the domain model simple and focused. The current application doesn't require
     * navigating from Loan to Payments, so we follow the YAGNI principle.
     * <p>
     * Benefits:
     * - Simpler entity management
     * - No risk of accidentally loading large payment collections
     * - Clear unidirectional dependency (Payment depends on Loan, not vice versa)
     * - Easier testing and mocking
     * <p>
     * If you need to query payments for a loan, use PaymentRepository directly:
     * paymentRepository.findByLoanId(loanId)
     */

    @PrePersist
    public void prePersist() {
        if (remainingBalance == null) {
            remainingBalance = loanAmount;
        }
        if (status == null) {
            status = LoanStatus.ACTIVE;
        }
    }
}
