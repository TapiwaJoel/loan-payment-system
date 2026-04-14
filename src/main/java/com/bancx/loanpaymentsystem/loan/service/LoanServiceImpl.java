package com.bancx.loanpaymentsystem.loan.service;

import com.bancx.loanpaymentsystem.exception.LoanNotFoundException;
import com.bancx.loanpaymentsystem.loan.dto.CreateLoanRequest;
import com.bancx.loanpaymentsystem.loan.dto.LoanResponse;
import com.bancx.loanpaymentsystem.loan.model.Loan;
import com.bancx.loanpaymentsystem.loan.model.LoanStatus;
import com.bancx.loanpaymentsystem.loan.repository.LoanRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoanServiceImpl implements LoanService {

    private final LoanRepository loanRepository;

    @Override
    @Transactional
    public LoanResponse createLoan(CreateLoanRequest request) {
        log.info("Creating new loan with amount: {} and term: {} months", request.getLoanAmount(), request.getTerm());

        Loan loan = Loan.builder()
                .loanAmount(request.getLoanAmount())
                .term(request.getTerm())
                .remainingBalance(request.getLoanAmount())
                .status(LoanStatus.ACTIVE)
                .build();

        Loan savedLoan = loanRepository.save(loan);
        log.info("Successfully created loan with ID: {}", savedLoan.getLoanId());

        return mapToResponse(savedLoan);
    }

    @Override
    @Transactional(readOnly = true)
    public LoanResponse getLoanById(Long loanId) {
        log.debug("Retrieving loan with ID: {}", loanId);

        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> {
                    log.warn("Loan not found with ID: {}", loanId);
                    return new LoanNotFoundException(loanId);
                });

        log.debug("Successfully retrieved loan with ID: {}", loanId);
        return mapToResponse(loan);
    }

    @Override
    @Transactional
    public void updateLoanBalance(Long loanId, BigDecimal paymentAmount) {
        log.debug("Updating loan balance for loan ID: {} with payment amount: {}", loanId, paymentAmount);

        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> {
                    log.warn("Loan not found with ID: {} during balance update", loanId);
                    return new LoanNotFoundException(loanId);
                });

        BigDecimal newBalance = loan.getRemainingBalance().subtract(paymentAmount);
        loan.setRemainingBalance(newBalance);

        if (newBalance.compareTo(BigDecimal.ZERO) == 0) {
            loan.setStatus(LoanStatus.SETTLED);
            log.info("Loan ID: {} has been fully paid and marked as SETTLED", loanId);
        } else {
            log.info("Updated loan ID: {} balance from {} to {}",
                    loanId, loan.getRemainingBalance().add(paymentAmount), newBalance);
        }

        loanRepository.save(loan);
    }

    private LoanResponse mapToResponse(Loan loan) {
        return LoanResponse.builder()
                .loanId(loan.getLoanId())
                .loanAmount(loan.getLoanAmount())
                .term(loan.getTerm())
                .remainingBalance(loan.getRemainingBalance())
                .status(loan.getStatus())
                .build();
    }
}
