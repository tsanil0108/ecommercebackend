package com.ecommerce.controller;

import com.ecommerce.dto.request.*;
import com.ecommerce.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;


    @PostMapping("/register")
    public ResponseEntity<?> register(
            @Valid
            @RequestBody
            RegisterRequest request
    ) {

        return ResponseEntity.ok(
                authService.register(
                        request
                )
        );
    }


    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid
            @RequestBody
            LoginRequest request
    ) {

        return ResponseEntity.ok(
                authService.login(
                        request
                )
        );
    }


    // =====================================================
    // FORGOT PASSWORD
    // =====================================================

    @PostMapping(
            "/forgot-password/send-otp"
    )
    public ResponseEntity<?> sendOtp(
            @Valid
            @RequestBody
            SendOtpRequest request
    ) {

        return ResponseEntity.ok(
                authService
                        .sendPasswordResetOtp(
                                request
                        )
        );
    }


    @PostMapping(
            "/forgot-password/verify-otp"
    )
    public ResponseEntity<?> verifyOtp(
            @Valid
            @RequestBody
            VerifyOtpRequest request
    ) {

        return ResponseEntity.ok(
                authService
                        .verifyPasswordResetOtp(
                                request
                        )
        );
    }


    @PostMapping(
            "/forgot-password/reset-password"
    )
    public ResponseEntity<?> resetPassword(
            @Valid
            @RequestBody
            ResetPasswordRequest request
    ) {

        return ResponseEntity.ok(
                authService
                        .resetPassword(
                                request
                        )
        );
    }
}