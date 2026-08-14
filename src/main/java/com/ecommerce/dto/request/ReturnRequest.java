package com.ecommerce.dto.request;

import lombok.*;

import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ReturnRequest {
    private Long orderId;
    private String reason;
    private List<ReturnItemRequest> items;

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ReturnItemRequest {
        private Long orderItemId;
        private Integer quantity;
        private String reason;
    }
}