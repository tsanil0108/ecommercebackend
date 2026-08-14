package com.ecommerce.dto.response;

import com.ecommerce.enums.ProductStatus;
import lombok.*;

import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductResponse {
    private Long id;
    private String name;
    private String slug;
    private String shortDescription;
    private String categoryName;
    private String brandName;
    private String thumbnailUrl;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private boolean featured;
    private boolean newArrival;
    private boolean bestSeller;
    private ProductStatus status;
    private Double averageRating;
}