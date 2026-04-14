package com.bancx.loanpaymentsystem.loan.repository;

import com.bancx.loanpaymentsystem.loan.model.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {
}
