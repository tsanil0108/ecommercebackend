package com.ecommerce.service;

import com.ecommerce.dto.request.*;
import com.ecommerce.dto.response.*;

public interface AuthService {

    RegisterResponse register(
            RegisterRequest request
    );

    LoginResponse login(
            LoginRequest request
    );

    OtpResponse sendPasswordResetOtp(
            SendOtpRequest request
    );

    VerifyOtpResponse verifyPasswordResetOtp(
            VerifyOtpRequest request
    );

    MessageResponse resetPassword(
            ResetPasswordRequest request
    );
}