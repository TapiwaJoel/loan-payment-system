package com.bancx.loanpaymentsystem.payment;

import com.bancx.loanpaymentsystem.exception.InvalidPaymentException;
import com.bancx.loanpaymentsystem.exception.LoanNotFoundException;
import com.bancx.loanpaymentsystem.loan.model.Loan;
import com.bancx.loanpaymentsystem.loan.model.LoanStatus;
import com.bancx.loanpaymentsystem.loan.repository.LoanRepository;
import com.bancx.loanpaymentsystem.loan.service.LoanService;
import com.bancx.loanpaymentsystem.payment.dto.CreatePaymentRequest;
import com.bancx.loanpaymentsystem.payment.dto.PaymentResponse;
import com.bancx.loanpaymentsystem.payment.model.Payment;
import com.bancx.loanpaymentsystem.payment.repository.PaymentRepository;
import com.bancx.loanpaymentsystem.payment.service.PaymentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private LoanService loanService;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    private Loan activeLoan;
    private Payment payment;
    private CreatePaymentRequest paymentRequest;

    @BeforeEach
    void setUp() {
        activeLoan = Loan.builder()
                .loanId(1L)
                .loanAmount(new BigDecimal("10000.00"))
                .term(12)
                .remainingBalance(new BigDecimal("10000.00"))
                .status(LoanStatus.ACTIVE)
                .build();

        payment = Payment.builder()
                .paymentId(1L)
                .loanId(1L)
                .paymentAmount(new BigDecimal("5000.00"))
                .paymentDate(LocalDateTime.now())
                .build();

        paymentRequest = CreatePaymentRequest.builder()
                .loanId(1L)
                .paymentAmount(new BigDecimal("5000.00"))
                .build();
    }

    @Test
    void processPayment_ShouldProcessPaymentSuccessfully() {
        // Given
        Loan updatedLoan = Loan.builder()
                .loanId(1L)
                .loanAmount(new BigDecimal("10000.00"))
                .term(12)
                .remainingBalance(new BigDecimal("5000.00"))
                .status(LoanStatus.ACTIVE)
                .build();

        when(loanRepository.findById(1L))
                .thenReturn(Optional.of(activeLoan))
                .thenReturn(Optional.of(updatedLoan));
        when(paymentRepository.save(any(Payment.class))).thenReturn(payment);
        doNothing().when(loanService).updateLoanBalance(eq(1L), any(BigDecimal.class));

        // When
        PaymentResponse response = paymentService.processPayment(paymentRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getPaymentId()).isEqualTo(1L);
        assertThat(response.getLoanId()).isEqualTo(1L);
        assertThat(response.getPaymentAmount()).isEqualByComparingTo(new BigDecimal("5000.00"));
        assertThat(response.getRemainingLoanBalance()).isEqualByComparingTo(new BigDecimal("5000.00"));
        assertThat(response.getLoanStatus()).isEqualTo("ACTIVE");

        verify(paymentRepository, times(1)).save(any(Payment.class));
        verify(loanService, times(1)).updateLoanBalance(1L, new BigDecimal("5000.00"));
    }

    @Test
    void processPayment_ShouldSettleLoan_WhenFullPaymentIsMade() {
        // Given
        CreatePaymentRequest fullPaymentRequest = CreatePaymentRequest.builder()
                .loanId(1L)
                .paymentAmount(new BigDecimal("10000.00"))
                .build();

        Payment fullPayment = Payment.builder()
                .paymentId(2L)
                .loanId(1L)
                .paymentAmount(new BigDecimal("10000.00"))
                .paymentDate(LocalDateTime.now())
                .build();

        Loan settledLoan = Loan.builder()
                .loanId(1L)
                .loanAmount(new BigDecimal("10000.00"))
                .term(12)
                .remainingBalance(BigDecimal.ZERO)
                .status(LoanStatus.SETTLED)
                .build();

        when(loanRepository.findById(1L))
                .thenReturn(Optional.of(activeLoan))
                .thenReturn(Optional.of(settledLoan));
        when(paymentRepository.save(any(Payment.class))).thenReturn(fullPayment);
        doNothing().when(loanService).updateLoanBalance(eq(1L), any(BigDecimal.class));

        // When
        PaymentResponse response = paymentService.processPayment(fullPaymentRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getRemainingLoanBalance()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(response.getLoanStatus()).isEqualTo("SETTLED");

        verify(loanService, times(1)).updateLoanBalance(1L, new BigDecimal("10000.00"));
    }

    @Test
    void processPayment_ShouldThrowException_WhenLoanNotFound() {
        // Given
        when(loanRepository.findById(999L)).thenReturn(Optional.empty());

        CreatePaymentRequest invalidRequest = CreatePaymentRequest.builder()
                .loanId(999L)
                .paymentAmount(new BigDecimal("1000.00"))
                .build();

        // When & Then
        assertThatThrownBy(() -> paymentService.processPayment(invalidRequest))
                .isInstanceOf(LoanNotFoundException.class)
                .hasMessageContaining("Loan not found with ID: 999");

        verify(paymentRepository, never()).save(any(Payment.class));
        verify(loanService, never()).updateLoanBalance(any(Long.class), any(BigDecimal.class));
    }

    @Test
    void processPayment_ShouldThrowException_WhenPaymentExceedsBalance() {
        // Given
        CreatePaymentRequest overpaymentRequest = CreatePaymentRequest.builder()
                .loanId(1L)
                .paymentAmount(new BigDecimal("15000.00"))
                .build();

        when(loanRepository.findById(1L)).thenReturn(Optional.of(activeLoan));

        // When & Then
        assertThatThrownBy(() -> paymentService.processPayment(overpaymentRequest))
                .isInstanceOf(InvalidPaymentException.class)
                .hasMessageContaining("Payment amount 15000.00 exceeds remaining loan balance 10000.00");

        verify(paymentRepository, never()).save(any(Payment.class));
        verify(loanService, never()).updateLoanBalance(any(Long.class), any(BigDecimal.class));
    }

    @Test
    void processPayment_ShouldThrowException_WhenPaymentAmountIsZero() {
        // Given
        CreatePaymentRequest zeroPaymentRequest = CreatePaymentRequest.builder()
                .loanId(1L)
                .paymentAmount(BigDecimal.ZERO)
                .build();

        when(loanRepository.findById(1L)).thenReturn(Optional.of(activeLoan));

        // When & Then
        assertThatThrownBy(() -> paymentService.processPayment(zeroPaymentRequest))
                .isInstanceOf(InvalidPaymentException.class)
                .hasMessageContaining("Payment amount must be positive");

        verify(paymentRepository, never()).save(any(Payment.class));
        verify(loanService, never()).updateLoanBalance(any(Long.class), any(BigDecimal.class));
    }

    @Test
    void processPayment_ShouldThrowException_WhenPaymentAmountIsNegative() {
        // Given
        CreatePaymentRequest negativePaymentRequest = CreatePaymentRequest.builder()
                .loanId(1L)
                .paymentAmount(new BigDecimal("-1000.00"))
                .build();

        when(loanRepository.findById(1L)).thenReturn(Optional.of(activeLoan));

        // When & Then
        assertThatThrownBy(() -> paymentService.processPayment(negativePaymentRequest))
                .isInstanceOf(InvalidPaymentException.class)
                .hasMessageContaining("Payment amount must be positive");

        verify(paymentRepository, never()).save(any(Payment.class));
        verify(loanService, never()).updateLoanBalance(any(Long.class), any(BigDecimal.class));
    }
}
