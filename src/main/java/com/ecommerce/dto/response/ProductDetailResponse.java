package com.ecommerce.dto.response;

import com.ecommerce.enums.ProductStatus;
import lombok.*;

import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductDetailResponse {
    private Long id;
    private String name;
    private String slug;
    private String shortDescription;
    private String description;
    private String seoTitle;
    private String seoDescription;
    private Long categoryId;
    private String categoryName;
    private Long brandId;
    private String brandName;
    private boolean featured;
    private boolean newArrival;
    private boolean bestSeller;
    private ProductStatus status;
    private List<ProductVariantResponse> variants;
    private List<String> imageUrls;
    private Double averageRating;
    private Long reviewCount;
}