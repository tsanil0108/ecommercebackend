package com.ecommerce.service.impl;

import com.ecommerce.service.SmsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Slf4j
@Service
public class SmsServiceImpl implements SmsService {

    @Value("${sms.twilio.account-sid:}")
    private String accountSid;

    @Value("${sms.twilio.auth-token:}")
    private String authToken;

    @Value("${sms.twilio.from-number:}")
    private String fromNumber;

    @Override
    public void sendPasswordResetOtp(
            String mobile,
            String otp
    ) {

        if (
                accountSid == null ||
                        accountSid.isBlank() ||
                        authToken == null ||
                        authToken.isBlank() ||
                        fromNumber == null ||
                        fromNumber.isBlank()
        ) {
            throw new IllegalStateException(
                    "SMS service is not configured"
            );
        }

        try {

            String body =
                    "To=" +
                            encode(normalizeIndianMobile(mobile)) +

                            "&From=" +
                            encode(fromNumber) +

                            "&Body=" +
                            encode(
                                    "Your VRANDIKA password reset OTP is "
                                            + otp
                                            + ". Valid for 5 minutes."
                            );

            String credentials =
                    accountSid +
                            ":" +
                            authToken;

            String authorization =
                    Base64.getEncoder()
                            .encodeToString(
                                    credentials.getBytes(
                                            StandardCharsets.UTF_8
                                    )
                            );

            HttpRequest request =
                    HttpRequest
                            .newBuilder()
                            .uri(
                                    URI.create(
                                            "https://api.twilio.com/2010-04-01/Accounts/"
                                                    + accountSid
                                                    + "/Messages.json"
                                    )
                            )
                            .header(
                                    "Authorization",
                                    "Basic " +
                                            authorization
                            )
                            .header(
                                    "Content-Type",
                                    "application/x-www-form-urlencoded"
                            )
                            .POST(
                                    HttpRequest.BodyPublishers.ofString(
                                            body
                                    )
                            )
                            .build();

            HttpResponse<String> response =
                    HttpClient
                            .newHttpClient()
                            .send(
                                    request,
                                    HttpResponse.BodyHandlers.ofString()
                            );

            if (
                    response.statusCode() < 200 ||
                            response.statusCode() >= 300
            ) {

                log.error(
                        "SMS provider error. Status={}, Body={}",
                        response.statusCode(),
                        response.body()
                );

                throw new IllegalStateException(
                        "Unable to send OTP by SMS"
                );
            }

        } catch (
                InterruptedException exception
        ) {

            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "SMS sending interrupted",
                    exception
            );

        } catch (Exception exception) {

            throw new IllegalStateException(
                    "Unable to send OTP by SMS",
                    exception
            );
        }
    }

    private String encode(
            String value
    ) {
        return URLEncoder.encode(
                value,
                StandardCharsets.UTF_8
        );
    }

    private String normalizeIndianMobile(
            String mobile
    ) {

        String normalized =
                mobile.replaceAll(
                        "[^0-9+]",
                        ""
                );

        if (
                normalized.matches(
                        "\\d{10}"
                )
        ) {
            return "+91" +
                    normalized;
        }

        if (
                normalized.matches(
                        "91\\d{10}"
                )
        ) {
            return "+" +
                    normalized;
        }

        return normalized;
    }
}