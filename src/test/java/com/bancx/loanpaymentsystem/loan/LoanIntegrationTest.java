package com.bancx.loanpaymentsystem.loan;

import com.bancx.loanpaymentsystem.loan.dto.CreateLoanRequest;
import com.bancx.loanpaymentsystem.loan.dto.LoanResponse;
import com.bancx.loanpaymentsystem.loan.model.LoanStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Full-stack integration tests for the Loan API endpoints.
 * <p>
 * Test Scope: HTTP Request → Controller → Service → Repository → H2 Database
 * <p>
 * These tests use {@code @SpringBootTest} to load the complete Spring application context
 * with all real beans (no mocks). They test the entire flow from HTTP endpoints through
 * to database persistence and back.
 * <p>
 * Database: H2 in-memory database (configured in application.yaml)
 * - Fast execution and simple setup for development/CI
 * - Trade-off: Not testing against production database (PostgreSQL/MySQL)
 * - For production-like testing, consider using TestContainers
 * <p>
 * Test Strategy:
 * - Unit tests: Test service logic in isolation (LoanServiceImplTest)
 * - Integration tests (this class): Test complete HTTP-to-database flow
 * <p>
 * Coverage: Loan creation, retrieval, validation, and error handling
 */
@SpringBootTest
@AutoConfigureMockMvc
class LoanIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createLoan_ShouldReturnCreatedLoan() throws Exception {
        // Given
        CreateLoanRequest request = CreateLoanRequest.builder()
                .loanAmount(new BigDecimal("25000.00"))
                .term(24)
                .build();

        // When & Then
        MvcResult result = mockMvc.perform(post("/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.loanId").exists())
                .andExpect(jsonPath("$.loanAmount").value(25000.00))
                .andExpect(jsonPath("$.term").value(24))
                .andExpect(jsonPath("$.remainingBalance").value(25000.00))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        LoanResponse response = objectMapper.readValue(responseBody, LoanResponse.class);
        assertThat(response.getLoanId()).isNotNull();
    }

    @Test
    void createLoan_ShouldReturnBadRequest_WhenLoanAmountIsNull() throws Exception {
        // Given
        CreateLoanRequest request = CreateLoanRequest.builder()
                .term(12)
                .build();

        // When & Then
        mockMvc.perform(post("/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Loan amount is required"));
    }

    @Test
    void createLoan_ShouldReturnBadRequest_WhenTermIsNull() throws Exception {
        // Given
        CreateLoanRequest request = CreateLoanRequest.builder()
                .loanAmount(new BigDecimal("10000.00"))
                .build();

        // When & Then
        mockMvc.perform(post("/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Term is required"));
    }

    @Test
    void getLoan_ShouldReturnLoan_WhenLoanExists() throws Exception {
        // Given - Create a loan first
        CreateLoanRequest createRequest = CreateLoanRequest.builder()
                .loanAmount(new BigDecimal("15000.00"))
                .term(18)
                .build();

        MvcResult createResult = mockMvc.perform(post("/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        String createResponseBody = createResult.getResponse().getContentAsString();
        LoanResponse createdLoan = objectMapper.readValue(createResponseBody, LoanResponse.class);
        Long loanId = createdLoan.getLoanId();

        // When & Then
        mockMvc.perform(get("/loans/" + loanId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.loanId").value(loanId))
                .andExpect(jsonPath("$.loanAmount").value(15000.00))
                .andExpect(jsonPath("$.term").value(18))
                .andExpect(jsonPath("$.remainingBalance").value(15000.00))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void getLoan_ShouldReturnNotFound_WhenLoanDoesNotExist() throws Exception {
        // When & Then
        mockMvc.perform(get("/loans/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Loan not found with ID: 99999"));
    }
}
