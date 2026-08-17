package com.ecommerce.service;

public interface EmailService {

    void sendPasswordResetOtp(
            String email,
            String name,
            String otp
    );
}