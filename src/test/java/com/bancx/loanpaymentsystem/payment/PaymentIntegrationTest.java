package com.bancx.loanpaymentsystem.payment;

import com.bancx.loanpaymentsystem.loan.dto.CreateLoanRequest;
import com.bancx.loanpaymentsystem.loan.dto.LoanResponse;
import com.bancx.loanpaymentsystem.payment.dto.CreatePaymentRequest;
import com.bancx.loanpaymentsystem.payment.dto.PaymentResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Full-stack integration tests for the Payment API endpoints.
 * <p>
 * Test Scope: HTTP Request → Controller → Service → Repository → H2 Database
 * <p>
 * These tests use {@code @SpringBootTest} to load the complete Spring application context
 * with all real beans (no mocks). They test the entire flow from HTTP endpoints through
 * to database persistence, including cross-domain operations (Payment → Loan updates).
 * <p>
 * Database: H2 in-memory database (configured in application.yaml)
 * - Fast execution and simple setup for development/CI
 * - Trade-off: Not testing against production database (PostgreSQL/MySQL)
 * - For production-like testing, consider using TestContainers
 * <p>
 * Test Strategy:
 * - Unit tests: Test service logic in isolation (PaymentServiceImplTest)
 * - Integration tests (this class): Test complete HTTP-to-database flow
 * <p>
 * Coverage: Payment processing, loan balance updates, loan settlement, validation, and error handling
 */
@SpringBootTest
@AutoConfigureMockMvc
class PaymentIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createPayment_ShouldProcessPaymentSuccessfully() throws Exception {
        // Given - Create a loan first
        CreateLoanRequest loanRequest = CreateLoanRequest.builder()
                .loanAmount(new BigDecimal("20000.00"))
                .term(12)
                .build();

        MvcResult loanResult = mockMvc.perform(post("/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loanRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        String loanResponseBody = loanResult.getResponse().getContentAsString();
        LoanResponse createdLoan = objectMapper.readValue(loanResponseBody, LoanResponse.class);
        Long loanId = createdLoan.getLoanId();

        CreatePaymentRequest paymentRequest = CreatePaymentRequest.builder()
                .loanId(loanId)
                .paymentAmount(new BigDecimal("5000.00"))
                .build();

        // When & Then
        mockMvc.perform(post("/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(paymentRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.paymentId").exists())
                .andExpect(jsonPath("$.loanId").value(loanId))
                .andExpect(jsonPath("$.paymentAmount").value(5000.00))
                .andExpect(jsonPath("$.remainingLoanBalance").value(15000.00))
                .andExpect(jsonPath("$.loanStatus").value("ACTIVE"));
    }

    @Test
    void createPayment_ShouldSettleLoan_WhenFullPaymentIsMade() throws Exception {
        // Given - Create a loan first
        CreateLoanRequest loanRequest = CreateLoanRequest.builder()
                .loanAmount(new BigDecimal("10000.00"))
                .term(12)
                .build();

        MvcResult loanResult = mockMvc.perform(post("/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loanRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        String loanResponseBody = loanResult.getResponse().getContentAsString();
        LoanResponse createdLoan = objectMapper.readValue(loanResponseBody, LoanResponse.class);
        Long loanId = createdLoan.getLoanId();

        CreatePaymentRequest paymentRequest = CreatePaymentRequest.builder()
                .loanId(loanId)
                .paymentAmount(new BigDecimal("10000.00"))
                .build();

        // When & Then
        mockMvc.perform(post("/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(paymentRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.paymentId").exists())
                .andExpect(jsonPath("$.loanId").value(loanId))
                .andExpect(jsonPath("$.paymentAmount").value(10000.00))
                .andExpect(jsonPath("$.remainingLoanBalance").value(0))
                .andExpect(jsonPath("$.loanStatus").value("SETTLED"));
    }

    @Test
    void createPayment_ShouldReturnBadRequest_WhenPaymentExceedsBalance() throws Exception {
        // Given - Create a loan first
        CreateLoanRequest loanRequest = CreateLoanRequest.builder()
                .loanAmount(new BigDecimal("5000.00"))
                .term(6)
                .build();

        MvcResult loanResult = mockMvc.perform(post("/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loanRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        String loanResponseBody = loanResult.getResponse().getContentAsString();
        LoanResponse createdLoan = objectMapper.readValue(loanResponseBody, LoanResponse.class);
        Long loanId = createdLoan.getLoanId();

        CreatePaymentRequest paymentRequest = CreatePaymentRequest.builder()
                .loanId(loanId)
                .paymentAmount(new BigDecimal("6000.00"))
                .build();

        // When & Then
        mockMvc.perform(post("/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(paymentRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Payment amount 6000.00 exceeds remaining loan balance 5000.00"));
    }

    @Test
    void createPayment_ShouldReturnNotFound_WhenLoanDoesNotExist() throws Exception {
        // Given
        CreatePaymentRequest paymentRequest = CreatePaymentRequest.builder()
                .loanId(99999L)
                .paymentAmount(new BigDecimal("1000.00"))
                .build();

        // When & Then
        mockMvc.perform(post("/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(paymentRequest)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Loan not found with ID: 99999"));
    }

    @Test
    void createPayment_ShouldReturnBadRequest_WhenLoanIdIsNull() throws Exception {
        // Given
        CreatePaymentRequest paymentRequest = CreatePaymentRequest.builder()
                .paymentAmount(new BigDecimal("1000.00"))
                .build();

        // When & Then
        mockMvc.perform(post("/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(paymentRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Loan ID is required"));
    }

    @Test
    void createPayment_ShouldReturnBadRequest_WhenPaymentAmountIsNull() throws Exception {
        // Given
        CreatePaymentRequest paymentRequest = CreatePaymentRequest.builder()
                .loanId(1L)
                .build();

        // When & Then
        mockMvc.perform(post("/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(paymentRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Payment amount is required"));
    }
}
