package com.ecommerce.dto.response;

import com.ecommerce.enums.ReturnStatus;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReturnResponse {

    private Long id;

    private Long orderId;

    private String orderNumber;

    private Long userId;

    private String customerName;

    private String customerEmail;

    private ReturnStatus status;

    private String reason;

    private BigDecimal refundAmount;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private List<ReturnItemResponse> items;


    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ReturnItemResponse {

        private Long returnItemId;

        private Long orderItemId;

        private Long productId;

        private String productName;

        private String sku;

        private String size;

        private String color;

        private Integer purchasedQuantity;

        private Integer quantity;

        private BigDecimal unitPrice;

        private BigDecimal refundAmount;

        private String reason;
    }
}