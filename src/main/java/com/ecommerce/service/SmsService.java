package com.ecommerce.service;

public interface SmsService {

    void sendPasswordResetOtp(
            String mobile,
            String otp
    );
}