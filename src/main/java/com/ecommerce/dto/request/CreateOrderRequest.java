package com.ecommerce.dto.request;

import com.ecommerce.enums.PaymentMethod;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CreateOrderRequest {
    private Long addressId;
    private PaymentMethod paymentMethod;
    private String couponCode;
}