package com.bancx.loanpaymentsystem.payment.service;

import com.bancx.loanpaymentsystem.payment.dto.CreatePaymentRequest;
import com.bancx.loanpaymentsystem.payment.dto.PaymentResponse;

public interface PaymentService {
    PaymentResponse processPayment(CreatePaymentRequest request);
}
