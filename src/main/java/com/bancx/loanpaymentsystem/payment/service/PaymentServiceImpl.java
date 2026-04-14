package com.bancx.loanpaymentsystem.payment.service;

import com.bancx.loanpaymentsystem.exception.InvalidPaymentException;
import com.bancx.loanpaymentsystem.exception.LoanNotFoundException;
import com.bancx.loanpaymentsystem.loan.model.Loan;
import com.bancx.loanpaymentsystem.loan.repository.LoanRepository;
import com.bancx.loanpaymentsystem.loan.service.LoanService;
import com.bancx.loanpaymentsystem.payment.dto.CreatePaymentRequest;
import com.bancx.loanpaymentsystem.payment.dto.PaymentResponse;
import com.bancx.loanpaymentsystem.payment.model.Payment;
import com.bancx.loanpaymentsystem.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final LoanRepository loanRepository;
    private final LoanService loanService;

    @Override
    @Transactional
    public PaymentResponse processPayment(CreatePaymentRequest request) {
        log.info("Processing payment of {} for loan ID: {}", request.getPaymentAmount(), request.getLoanId());

        // Validate loan exists
        Loan loan = loanRepository.findById(request.getLoanId())
                .orElseThrow(() -> {
                    log.warn("Payment rejected: Loan not found with ID: {}", request.getLoanId());
                    return new LoanNotFoundException(request.getLoanId());
                });

        // Validate payment amount does not exceed remaining balance
        if (request.getPaymentAmount().compareTo(loan.getRemainingBalance()) > 0) {
            log.warn("Payment rejected: Amount {} exceeds remaining balance {} for loan ID: {}",
                    request.getPaymentAmount(), loan.getRemainingBalance(), request.getLoanId());
            throw new InvalidPaymentException(
                    String.format("Payment amount %.2f exceeds remaining loan balance %.2f",
                            request.getPaymentAmount(), loan.getRemainingBalance())
            );
        }

        // Validate payment amount is positive
        if (request.getPaymentAmount().compareTo(BigDecimal.ZERO) <= 0) {
            log.warn("Payment rejected: Invalid payment amount {} for loan ID: {}",
                    request.getPaymentAmount(), request.getLoanId());
            throw new InvalidPaymentException("Payment amount must be positive");
        }

        // Create and save payment
        Payment payment = Payment.builder()
                .loanId(request.getLoanId())
                .paymentAmount(request.getPaymentAmount())
                .paymentDate(LocalDateTime.now())
                .build();

        Payment savedPayment = paymentRepository.save(payment);
        log.debug("Payment saved with ID: {}", savedPayment.getPaymentId());

        // Update loan balance
        loanService.updateLoanBalance(request.getLoanId(), request.getPaymentAmount());

        // Fetch updated loan to get new balance and status
        Loan updatedLoan = loanRepository.findById(request.getLoanId())
                .orElseThrow(() -> new LoanNotFoundException(request.getLoanId()));

        log.info("Payment processed successfully. Payment ID: {}, Remaining balance: {}, Loan status: {}",
                savedPayment.getPaymentId(), updatedLoan.getRemainingBalance(), updatedLoan.getStatus());

        return PaymentResponse.builder()
                .paymentId(savedPayment.getPaymentId())
                .loanId(savedPayment.getLoanId())
                .paymentAmount(savedPayment.getPaymentAmount())
                .paymentDate(savedPayment.getPaymentDate())
                .remainingLoanBalance(updatedLoan.getRemainingBalance())
                .loanStatus(updatedLoan.getStatus().name())
                .build();
    }
}
