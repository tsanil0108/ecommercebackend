package com.ecommerce.service.impl;

import com.ecommerce.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Override
    public void sendPasswordResetOtp(
            String email,
            String name,
            String otp
    ) {

        SimpleMailMessage message =
                new SimpleMailMessage();

        message.setFrom(fromEmail);

        message.setTo(email);

        message.setSubject(
                "VRANDIKA Password Reset OTP"
        );

        message.setText(
                "Hello " + name + ",\n\n" +

                        "Your VRANDIKA password reset OTP is:\n\n" +

                        otp +

                        "\n\nThis OTP will expire in 5 minutes." +

                        "\n\nIf you did not request a password reset, please ignore this email." +

                        "\n\nRegards,\nVRANDIKA"
        );

        mailSender.send(message);
    }
}