package com.ecommerce.service;

import com.ecommerce.dto.request.ProductRequest;
import com.ecommerce.dto.response.ProductDetailResponse;
import com.ecommerce.dto.response.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

public interface ProductService {
    Page<ProductResponse> searchProducts(Long categoryId, BigDecimal minPrice, BigDecimal maxPrice,
                                         String keyword, Pageable pageable);
    ProductDetailResponse getProductBySlug(String slug);
    ProductDetailResponse getProductById(Long id);
    ProductDetailResponse createProduct(ProductRequest request);
    ProductDetailResponse updateProduct(Long id, ProductRequest request);
    void archiveProduct(Long id);

    Page<ProductResponse> adminSearchProducts(String keyword, Long categoryId,
                                              com.ecommerce.enums.ProductStatus status, Pageable pageable);
}