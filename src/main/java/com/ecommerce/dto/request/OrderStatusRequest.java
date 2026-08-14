package com.ecommerce.dto.request;

import com.ecommerce.enums.OrderStatus;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderStatusRequest {
    private OrderStatus status;
}