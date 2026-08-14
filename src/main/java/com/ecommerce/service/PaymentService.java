package com.ecommerce.service;

import com.ecommerce.dto.request.CreatePaymentRequest;
import com.ecommerce.dto.request.VerifyPaymentRequest;
import com.ecommerce.dto.response.PaymentResponse;

public interface PaymentService {
    PaymentResponse createRazorpayOrder(Long userId, CreatePaymentRequest request);
    PaymentResponse verifyPayment(Long userId, VerifyPaymentRequest request);
}