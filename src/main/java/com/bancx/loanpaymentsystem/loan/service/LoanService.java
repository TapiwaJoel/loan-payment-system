package com.bancx.loanpaymentsystem.loan.service;

import com.bancx.loanpaymentsystem.loan.dto.CreateLoanRequest;
import com.bancx.loanpaymentsystem.loan.dto.LoanResponse;

import java.math.BigDecimal;

public interface LoanService {
    LoanResponse createLoan(CreateLoanRequest request);
    LoanResponse getLoanById(Long loanId);
    void updateLoanBalance(Long loanId, BigDecimal paymentAmount);
}
