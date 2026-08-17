package com.ecommerce.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VerifyOtpResponse {

    private boolean verified;

    private String message;

    private String resetToken;

    private Integer resetTokenExpiresInSeconds;
}