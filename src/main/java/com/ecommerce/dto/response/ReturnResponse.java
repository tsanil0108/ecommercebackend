package com.ecommerce.dto.response;

import com.ecommerce.enums.ReturnStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ReturnResponse {
    private Long id;
    private Long orderId;
    private ReturnStatus status;
    private String reason;
    private BigDecimal refundAmount;
    private LocalDateTime createdAt;
    private List<ReturnItemResponse> items;

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ReturnItemResponse {
        private Long orderItemId;
        private String productName;
        private Integer quantity;
        private String reason;
    }
}