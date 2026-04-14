package com.bancx.loanpaymentsystem.payment.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long paymentId;

    /**
     * Foreign key reference to the Loan entity.
     * <p>
     * Design Decision: We use a primitive Long instead of @ManyToOne relationship
     * to maintain loose coupling between Payment and Loan domains. This follows
     * the YAGNI principle as current requirements don't need object navigation.
     * <p>
     * Benefits:
     * - Clean domain separation
     * - No lazy loading issues
     * - Simpler transaction management
     * - Explicit data fetching in service layer
     * <p>
     * If payment history queries are needed later, add a repository method:
     * List&lt;Payment&gt; findByLoanId(Long loanId) without changing this entity.
     */
    @Column(nullable = false)
    private Long loanId;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal paymentAmount;

    @Column(nullable = false)
    private LocalDateTime paymentDate;

    @PrePersist
    public void prePersist() {
        if (paymentDate == null) {
            paymentDate = LocalDateTime.now();
        }
    }
}
