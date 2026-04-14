package com.bancx.loanpaymentsystem.loan;

import com.bancx.loanpaymentsystem.exception.LoanNotFoundException;
import com.bancx.loanpaymentsystem.loan.dto.CreateLoanRequest;
import com.bancx.loanpaymentsystem.loan.dto.LoanResponse;
import com.bancx.loanpaymentsystem.loan.model.Loan;
import com.bancx.loanpaymentsystem.loan.model.LoanStatus;
import com.bancx.loanpaymentsystem.loan.repository.LoanRepository;
import com.bancx.loanpaymentsystem.loan.service.LoanServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoanServiceImplTest {

    @Mock
    private LoanRepository loanRepository;

    @InjectMocks
    private LoanServiceImpl loanService;

    private CreateLoanRequest createLoanRequest;
    private Loan loan;

    @BeforeEach
    void setUp() {
        createLoanRequest = CreateLoanRequest.builder()
                .loanAmount(new BigDecimal("10000.00"))
                .term(12)
                .build();

        loan = Loan.builder()
                .loanId(1L)
                .loanAmount(new BigDecimal("10000.00"))
                .term(12)
                .remainingBalance(new BigDecimal("10000.00"))
                .status(LoanStatus.ACTIVE)
                .build();
    }

    @Test
    void createLoan_ShouldCreateLoanSuccessfully() {
        // Given
        when(loanRepository.save(any(Loan.class))).thenReturn(loan);

        // When
        LoanResponse response = loanService.createLoan(createLoanRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getLoanId()).isEqualTo(1L);
        assertThat(response.getLoanAmount()).isEqualByComparingTo(new BigDecimal("10000.00"));
        assertThat(response.getTerm()).isEqualTo(12);
        assertThat(response.getRemainingBalance()).isEqualByComparingTo(new BigDecimal("10000.00"));
        assertThat(response.getStatus()).isEqualTo(LoanStatus.ACTIVE);

        verify(loanRepository, times(1)).save(any(Loan.class));
    }

    @Test
    void getLoanById_ShouldReturnLoan_WhenLoanExists() {
        // Given
        when(loanRepository.findById(1L)).thenReturn(Optional.of(loan));

        // When
        LoanResponse response = loanService.getLoanById(1L);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getLoanId()).isEqualTo(1L);
        assertThat(response.getLoanAmount()).isEqualByComparingTo(new BigDecimal("10000.00"));

        verify(loanRepository, times(1)).findById(1L);
    }

    @Test
    void getLoanById_ShouldThrowException_WhenLoanNotFound() {
        // Given
        when(loanRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> loanService.getLoanById(999L))
                .isInstanceOf(LoanNotFoundException.class)
                .hasMessageContaining("Loan not found with ID: 999");

        verify(loanRepository, times(1)).findById(999L);
    }

    @Test
    void updateLoanBalance_ShouldReduceBalance() {
        // Given
        when(loanRepository.findById(1L)).thenReturn(Optional.of(loan));
        when(loanRepository.save(any(Loan.class))).thenReturn(loan);

        // When
        loanService.updateLoanBalance(1L, new BigDecimal("5000.00"));

        // Then
        verify(loanRepository, times(1)).findById(1L);
        verify(loanRepository, times(1)).save(any(Loan.class));
        assertThat(loan.getRemainingBalance()).isEqualByComparingTo(new BigDecimal("5000.00"));
        assertThat(loan.getStatus()).isEqualTo(LoanStatus.ACTIVE);
    }

    @Test
    void updateLoanBalance_ShouldSettleLoan_WhenBalanceBecomesZero() {
        // Given
        when(loanRepository.findById(1L)).thenReturn(Optional.of(loan));
        when(loanRepository.save(any(Loan.class))).thenReturn(loan);

        // When
        loanService.updateLoanBalance(1L, new BigDecimal("10000.00"));

        // Then
        verify(loanRepository, times(1)).findById(1L);
        verify(loanRepository, times(1)).save(any(Loan.class));
        assertThat(loan.getRemainingBalance()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(loan.getStatus()).isEqualTo(LoanStatus.SETTLED);
    }

    @Test
    void updateLoanBalance_ShouldThrowException_WhenLoanNotFound() {
        // Given
        when(loanRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> loanService.updateLoanBalance(999L, new BigDecimal("1000.00")))
                .isInstanceOf(LoanNotFoundException.class)
                .hasMessageContaining("Loan not found with ID: 999");

        verify(loanRepository, times(1)).findById(999L);
        verify(loanRepository, never()).save(any(Loan.class));
    }
}
