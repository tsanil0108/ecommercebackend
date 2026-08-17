package com.ecommerce.dto.request;

import com.ecommerce.enums.OtpDeliveryMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SendOtpRequest {

    @NotBlank(message = "Email or mobile number is required")
    private String identifier;

    @NotNull(message = "OTP delivery method is required")
    private OtpDeliveryMethod method;
}