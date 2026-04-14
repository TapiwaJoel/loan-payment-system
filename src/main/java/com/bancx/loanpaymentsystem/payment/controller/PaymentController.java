package com.bancx.loanpaymentsystem.payment.controller;

import com.bancx.loanpaymentsystem.exception.ErrorResponse;
import com.bancx.loanpaymentsystem.payment.dto.CreatePaymentRequest;
import com.bancx.loanpaymentsystem.payment.dto.PaymentResponse;
import com.bancx.loanpaymentsystem.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Payment Management", description = "APIs for processing payments towards loans")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    @Operation(summary = "Process a payment", description = "Records a payment made towards a loan and updates the loan balance")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Payment processed successfully",
                    content = @Content(schema = @Schema(implementation = PaymentResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid payment (overpayment or invalid amount)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Loan not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<PaymentResponse> createPayment(@Valid @RequestBody CreatePaymentRequest request) {
        log.info("Received payment request for loan ID: {} with amount: {}", request.getLoanId(), request.getPaymentAmount());
        PaymentResponse response = paymentService.processPayment(request);
        log.info("Payment processed successfully. Payment ID: {}, Loan status: {}", response.getPaymentId(), response.getLoanStatus());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
