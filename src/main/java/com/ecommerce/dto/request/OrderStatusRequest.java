package com.ecommerce.dto.request;

import com.ecommerce.enums.OrderStatus;

import jakarta.validation.constraints.NotNull;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderStatusRequest {

    @NotNull(message = "Order status is required")
    private OrderStatus status;
}