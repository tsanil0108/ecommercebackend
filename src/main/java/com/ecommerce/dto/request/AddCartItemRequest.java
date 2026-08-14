package com.ecommerce.dto.request;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AddCartItemRequest {
    private Long variantId;
    private Integer quantity;
}