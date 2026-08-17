package com.ecommerce.service.impl;

import com.ecommerce.dto.request.*;
import com.ecommerce.dto.response.*;
import com.ecommerce.entity.Cart;
import com.ecommerce.entity.PasswordResetOtp;
import com.ecommerce.entity.Role;
import com.ecommerce.entity.User;
import com.ecommerce.enums.OtpDeliveryMethod;
import com.ecommerce.enums.RoleName;
import com.ecommerce.exception.InvalidCredentialsException;
import com.ecommerce.mapper.UserMapper;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.PasswordResetOtpRepository;
import com.ecommerce.repository.RoleRepository;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.security.JwtService;
import com.ecommerce.service.AuthService;
import com.ecommerce.service.EmailService;
import com.ecommerce.service.SmsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl
        implements AuthService {

    private static final int OTP_EXPIRY_MINUTES = 5;

    private static final int RESET_TOKEN_EXPIRY_MINUTES = 10;

    private static final int MAX_OTP_ATTEMPTS = 5;

    private final UserRepository userRepository;

    private final RoleRepository roleRepository;

    private final CartRepository cartRepository;

    private final PasswordResetOtpRepository
            passwordResetOtpRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtService jwtService;

    private final EmailService emailService;

    private final SmsService smsService;

    private final SecureRandom secureRandom =
            new SecureRandom();


    // =====================================================
    // REGISTER
    // =====================================================

    @Override
    @Transactional
    public RegisterResponse register(
            RegisterRequest request
    ) {

        if (
                userRepository.existsByEmail(
                        request.getEmail()
                )
        ) {
            throw new InvalidCredentialsException(
                    "Email already registered"
            );
        }

        Role customerRole =
                roleRepository
                        .findByName(
                                RoleName.CUSTOMER
                        )
                        .orElseThrow(
                                () ->
                                        new IllegalStateException(
                                                "CUSTOMER role not seeded in database"
                                        )
                        );

        User user =
                User.builder()
                        .name(
                                request.getName()
                        )
                        .email(
                                request.getEmail()
                        )
                        .password(
                                passwordEncoder.encode(
                                        request.getPassword()
                                )
                        )
                        .phone(
                                request.getPhone()
                        )
                        .role(
                                customerRole
                        )
                        .enabled(
                                true
                        )
                        .build();

        user =
                userRepository.save(
                        user
                );

        Cart cart =
                Cart.builder()
                        .user(user)
                        .build();

        cartRepository.save(
                cart
        );

        return UserMapper
                .toRegisterResponse(
                        user
                );
    }


    // =====================================================
    // LOGIN
    // =====================================================

    @Override
    public LoginResponse login(
            LoginRequest request
    ) {

        User user =
                userRepository
                        .findByEmail(
                                request.getEmail()
                        )
                        .orElseThrow(
                                () ->
                                        new InvalidCredentialsException(
                                                "Invalid email or password"
                                        )
                        );

        if (
                !passwordEncoder.matches(
                        request.getPassword(),
                        user.getPassword()
                )
        ) {
            throw new InvalidCredentialsException(
                    "Invalid email or password"
            );
        }

        if (
                !user.isEnabled()
        ) {
            throw new InvalidCredentialsException(
                    "Account is disabled"
            );
        }

        String token =
                jwtService.generateToken(
                        user
                );

        return UserMapper
                .toLoginResponse(
                        user,
                        token
                );
    }


    // =====================================================
    // SEND PASSWORD RESET OTP
    // =====================================================

    @Override
    @Transactional
    public OtpResponse sendPasswordResetOtp(
            SendOtpRequest request
    ) {

        String identifier =
                normalizeIdentifier(
                        request.getIdentifier(),
                        request.getMethod()
                );


        User user =
                findUserForOtp(
                        identifier,
                        request.getMethod()
                );


        if (
                !user.isEnabled()
        ) {
            throw new InvalidCredentialsException(
                    "Account is disabled"
            );
        }


        passwordResetOtpRepository
                .findTopByIdentifierAndUsedFalseOrderByCreatedAtDesc(
                        identifier
                )
                .ifPresent(
                        previousOtp -> {
                            previousOtp.setUsed(
                                    true
                            );

                            passwordResetOtpRepository.save(
                                    previousOtp
                            );
                        }
                );


        String otp =
                generateOtp();


        PasswordResetOtp resetOtp =
                PasswordResetOtp
                        .builder()
                        .user(
                                user
                        )
                        .identifier(
                                identifier
                        )
                        .deliveryMethod(
                                request.getMethod()
                        )
                        .otpHash(
                                passwordEncoder.encode(
                                        otp
                                )
                        )
                        .expiresAt(
                                LocalDateTime
                                        .now()
                                        .plusMinutes(
                                                OTP_EXPIRY_MINUTES
                                        )
                        )
                        .attempts(
                                0
                        )
                        .verified(
                                false
                        )
                        .used(
                                false
                        )
                        .build();


        passwordResetOtpRepository.save(
                resetOtp
        );


        try {

            if (
                    request.getMethod() ==
                            OtpDeliveryMethod.EMAIL
            ) {

                emailService
                        .sendPasswordResetOtp(
                                user.getEmail(),
                                user.getName(),
                                otp
                        );

            } else {

                smsService
                        .sendPasswordResetOtp(
                                user.getPhone(),
                                otp
                        );
            }

        } catch (
                RuntimeException exception
        ) {

            resetOtp.setUsed(
                    true
            );

            passwordResetOtpRepository.save(
                    resetOtp
            );

            throw exception;
        }


        return OtpResponse
                .builder()
                .success(
                        true
                )
                .message(
                        request.getMethod() ==
                                OtpDeliveryMethod.EMAIL

                                ? "OTP sent to your registered email"

                                : "OTP sent to your registered mobile number"
                )
                .expiresInSeconds(
                        OTP_EXPIRY_MINUTES *
                                60
                )
                .build();
    }


    // =====================================================
    // VERIFY OTP
    // =====================================================

    @Override
    @Transactional
    public VerifyOtpResponse verifyPasswordResetOtp(
            VerifyOtpRequest request
    ) {

        String identifier =
                request
                        .getIdentifier()
                        .trim()
                        .toLowerCase();


        PasswordResetOtp resetOtp =
                passwordResetOtpRepository
                        .findTopByIdentifierAndUsedFalseOrderByCreatedAtDesc(
                                identifier
                        )
                        .orElseThrow(
                                () ->
                                        new InvalidCredentialsException(
                                                "OTP request not found"
                                        )
                        );


        if (
                Boolean.TRUE.equals(
                        resetOtp.getUsed()
                )
        ) {
            throw new InvalidCredentialsException(
                    "OTP is no longer valid"
            );
        }


        if (
                resetOtp
                        .getExpiresAt()
                        .isBefore(
                                LocalDateTime.now()
                        )
        ) {

            resetOtp.setUsed(
                    true
            );

            passwordResetOtpRepository.save(
                    resetOtp
            );

            throw new InvalidCredentialsException(
                    "OTP has expired"
            );
        }


        if (
                resetOtp.getAttempts() >=
                        MAX_OTP_ATTEMPTS
        ) {

            resetOtp.setUsed(
                    true
            );

            passwordResetOtpRepository.save(
                    resetOtp
            );

            throw new InvalidCredentialsException(
                    "Too many incorrect OTP attempts. Request a new OTP."
            );
        }


        if (
                !passwordEncoder.matches(
                        request.getOtp(),
                        resetOtp.getOtpHash()
                )
        ) {

            resetOtp.setAttempts(
                    resetOtp.getAttempts() +
                            1
            );

            passwordResetOtpRepository.save(
                    resetOtp
            );

            throw new InvalidCredentialsException(
                    "Invalid OTP"
            );
        }


        String resetToken =
                UUID
                        .randomUUID()
                        .toString()
                        .replace(
                                "-",
                                ""
                        );


        resetOtp.setVerified(
                true
        );

        resetOtp.setResetToken(
                resetToken
        );

        resetOtp.setResetTokenExpiresAt(
                LocalDateTime
                        .now()
                        .plusMinutes(
                                RESET_TOKEN_EXPIRY_MINUTES
                        )
        );


        passwordResetOtpRepository.save(
                resetOtp
        );


        return VerifyOtpResponse
                .builder()
                .verified(
                        true
                )
                .message(
                        "OTP verified successfully"
                )
                .resetToken(
                        resetToken
                )
                .resetTokenExpiresInSeconds(
                        RESET_TOKEN_EXPIRY_MINUTES *
                                60
                )
                .build();
    }


    // =====================================================
    // RESET PASSWORD
    // =====================================================

    @Override
    @Transactional
    public MessageResponse resetPassword(
            ResetPasswordRequest request
    ) {

        if (
                !request
                        .getNewPassword()
                        .equals(
                                request
                                        .getConfirmPassword()
                        )
        ) {
            throw new InvalidCredentialsException(
                    "New password and confirm password do not match"
            );
        }


        PasswordResetOtp resetOtp =
                passwordResetOtpRepository
                        .findByResetTokenAndUsedFalse(
                                request.getResetToken()
                        )
                        .orElseThrow(
                                () ->
                                        new InvalidCredentialsException(
                                                "Invalid password reset token"
                                        )
                        );


        if (
                !Boolean.TRUE.equals(
                        resetOtp.getVerified()
                )
        ) {
            throw new InvalidCredentialsException(
                    "OTP verification is required"
            );
        }


        if (
                resetOtp.getResetTokenExpiresAt() ==
                        null ||
                        resetOtp
                                .getResetTokenExpiresAt()
                                .isBefore(
                                        LocalDateTime.now()
                                )
        ) {

            resetOtp.setUsed(
                    true
            );

            passwordResetOtpRepository.save(
                    resetOtp
            );

            throw new InvalidCredentialsException(
                    "Password reset session has expired"
            );
        }


        User user =
                resetOtp.getUser();


        if (
                passwordEncoder.matches(
                        request.getNewPassword(),
                        user.getPassword()
                )
        ) {
            throw new InvalidCredentialsException(
                    "New password cannot be the same as your current password"
            );
        }


        user.setPassword(
                passwordEncoder.encode(
                        request.getNewPassword()
                )
        );


        userRepository.save(
                user
        );


        resetOtp.setUsed(
                true
        );

        resetOtp.setResetToken(
                null
        );

        passwordResetOtpRepository.save(
                resetOtp
        );


        return MessageResponse
                .builder()
                .success(
                        true
                )
                .message(
                        "Password reset successfully. You can now login with your new password."
                )
                .build();
    }


    // =====================================================
    // HELPERS
    // =====================================================

    private User findUserForOtp(
            String identifier,
            OtpDeliveryMethod method
    ) {

        if (
                method ==
                        OtpDeliveryMethod.EMAIL
        ) {

            return userRepository
                    .findByEmail(
                            identifier
                    )
                    .orElseThrow(
                            () ->
                                    new InvalidCredentialsException(
                                            "No account found with this email address"
                                    )
                    );
        }


        return userRepository
                .findByPhone(
                        identifier
                )
                .orElseThrow(
                        () ->
                                new InvalidCredentialsException(
                                        "No account found with this mobile number"
                                )
                );
    }


    private String normalizeIdentifier(
            String identifier,
            OtpDeliveryMethod method
    ) {

        String value =
                identifier.trim();


        if (
                method ==
                        OtpDeliveryMethod.EMAIL
        ) {
            return value
                    .toLowerCase();
        }


        String mobile =
                value.replaceAll(
                        "\\D",
                        ""
                );


        if (
                mobile.length() ==
                        12 &&
                        mobile.startsWith(
                                "91"
                        )
        ) {

            mobile =
                    mobile.substring(
                            2
                    );
        }


        if (
                mobile.length() !=
                        10
        ) {
            throw new InvalidCredentialsException(
                    "Enter a valid 10 digit mobile number"
            );
        }


        return mobile;
    }


    private String generateOtp() {

        int number =
                100000 +
                        secureRandom.nextInt(
                                900000
                        );

        return String.valueOf(
                number
        );
    }
}