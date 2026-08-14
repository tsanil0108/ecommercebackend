package com.ecommerce.controller;

import com.ecommerce.dto.request.CreatePaymentRequest;
import com.ecommerce.dto.request.VerifyPaymentRequest;
import com.ecommerce.security.CurrentUser;
import com.ecommerce.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final CurrentUser currentUser;

    @PostMapping("/razorpay/order")
    public ResponseEntity<?> createOrder(Authentication auth, @Valid @RequestBody CreatePaymentRequest request) {
        return ResponseEntity.ok(paymentService.createRazorpayOrder(currentUser.id(auth), request));
    }

    @PostMapping("/razorpay/verify")
    public ResponseEntity<?> verify(Authentication auth, @Valid @RequestBody VerifyPaymentRequest request) {
        return ResponseEntity.ok(paymentService.verifyPayment(currentUser.id(auth), request));
    }
}