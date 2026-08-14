package com.ecommerce.dto.request;

import com.ecommerce.enums.ProductStatus;
import lombok.*;

import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductRequest {
    private String name;
    private String slug;
    private Long categoryId;
    private Long brandId;
    private String shortDescription;
    private String description;
    private String seoTitle;
    private String seoDescription;
    private boolean featured;
    private boolean newArrival;
    private boolean bestSeller;
    private ProductStatus status;
    private List<ProductVariantRequest> variants;
    private List<String> imageUrls;
}