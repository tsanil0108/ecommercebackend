package com.ecommerce.mapper;

import com.ecommerce.dto.response.CategoryResponse;
import com.ecommerce.dto.response.ProductDetailResponse;
import com.ecommerce.dto.response.ProductResponse;
import com.ecommerce.dto.response.ProductVariantResponse;
import com.ecommerce.entity.Category;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.ProductImage;
import com.ecommerce.entity.ProductVariant;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class ProductMapper {

    private ProductMapper() {}

    public static ProductResponse toResponse(Product product) {
        return toResponse(product, null);
    }

    public static ProductResponse toResponse(Product product, Double averageRating) {
        if (product == null) return null;

        BigDecimal minPrice = null;
        BigDecimal maxPrice = null;
        if (product.getVariants() != null && !product.getVariants().isEmpty()) {
            minPrice = product.getVariants().stream()
                    .map(ProductVariant::getSellingPrice)
                    .min(BigDecimal::compareTo)
                    .orElse(null);
            maxPrice = product.getVariants().stream()
                    .map(ProductVariant::getSellingPrice)
                    .max(BigDecimal::compareTo)
                    .orElse(null);
        }

        String thumbnailUrl = null;
        if (product.getImages() != null && !product.getImages().isEmpty()) {
            thumbnailUrl = product.getImages().stream()
                    .min((a, b) -> Integer.compare(a.getDisplayOrder(), b.getDisplayOrder()))
                    .map(ProductImage::getImageUrl)
                    .orElse(null);
        }

        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .slug(product.getSlug())
                .shortDescription(product.getShortDescription())
                .categoryName(product.getCategory() != null ? product.getCategory().getName() : null)
                .brandName(product.getBrand() != null ? product.getBrand().getName() : null)
                .thumbnailUrl(thumbnailUrl)
                .minPrice(minPrice)
                .maxPrice(maxPrice)
                .featured(product.isFeatured())
                .newArrival(product.isNewArrival())
                .bestSeller(product.isBestSeller())
                .status(product.getStatus())
                .averageRating(averageRating)
                .build();
    }

    public static ProductDetailResponse toDetailResponse(Product product, Double averageRating, Long reviewCount) {
        if (product == null) return null;

        List<ProductVariantResponse> variants = product.getVariants() == null
                ? Collections.emptyList()
                : product.getVariants().stream().map(ProductMapper::toVariantResponse).collect(Collectors.toList());

        List<String> imageUrls = product.getImages() == null
                ? Collections.emptyList()
                : product.getImages().stream()
                  .sorted((a, b) -> Integer.compare(a.getDisplayOrder(), b.getDisplayOrder()))
                  .map(ProductImage::getImageUrl)
                  .collect(Collectors.toList());

        return ProductDetailResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .slug(product.getSlug())
                .shortDescription(product.getShortDescription())
                .description(product.getDescription())
                .seoTitle(product.getSeoTitle())
                .seoDescription(product.getSeoDescription())
                .categoryId(product.getCategory() != null ? product.getCategory().getId() : null)
                .categoryName(product.getCategory() != null ? product.getCategory().getName() : null)
                .brandId(product.getBrand() != null ? product.getBrand().getId() : null)
                .brandName(product.getBrand() != null ? product.getBrand().getName() : null)
                .featured(product.isFeatured())
                .newArrival(product.isNewArrival())
                .bestSeller(product.isBestSeller())
                .status(product.getStatus())
                .variants(variants)
                .imageUrls(imageUrls)
                .averageRating(averageRating)
                .reviewCount(reviewCount)
                .build();
    }

    public static ProductVariantResponse toVariantResponse(ProductVariant variant) {
        if (variant == null) return null;
        return ProductVariantResponse.builder()
                .id(variant.getId())
                .sku(variant.getSku())
                .size(variant.getSize())
                .color(variant.getColor())
                .mrp(variant.getMrp())
                .sellingPrice(variant.getSellingPrice())
                .stockQuantity(variant.getStockQuantity())
                .active(variant.isActive())
                .build();
    }

    public static CategoryResponse toCategoryResponse(Category category) {
        if (category == null) return null;

        List<CategoryResponse> children = category.getChildren() == null
                ? Collections.emptyList()
                : category.getChildren().stream().map(ProductMapper::toCategoryResponse).collect(Collectors.toList());

        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .slug(category.getSlug())
                .parentId(category.getParent() != null ? category.getParent().getId() : null)
                .description(category.getDescription())
                .imageUrl(category.getImageUrl())
                .active(category.isActive())
                .children(children)
                .build();
    }
}