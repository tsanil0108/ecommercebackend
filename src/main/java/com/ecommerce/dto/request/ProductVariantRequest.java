package com.ecommerce.dto.request;

import lombok.*;

import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductVariantRequest {
    private Long id; // null for new variant, present when updating
    private String sku;
    private String size;
    private String color;
    private BigDecimal mrp;
    private BigDecimal sellingPrice;
    private Integer stockQuantity;
    private String barcode;
    private Double weight;
    private boolean active;
}