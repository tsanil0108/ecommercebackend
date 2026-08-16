package com.ecommerce.service.impl;

import com.ecommerce.dto.request.ProductRequest;
import com.ecommerce.dto.request.ProductVariantRequest;
import com.ecommerce.dto.response.ProductDetailResponse;
import com.ecommerce.dto.response.ProductResponse;
import com.ecommerce.entity.*;
import com.ecommerce.enums.ProductStatus;
import com.ecommerce.exception.ProductNotFoundException;
import com.ecommerce.mapper.ProductMapper;
import com.ecommerce.repository.*;
import com.ecommerce.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final ProductVariantRepository productVariantRepository;
    private final ProductImageRepository productImageRepository;
    private final ReviewRepository reviewRepository;
    private final InventoryRepository inventoryRepository;

    @Override
    public Page<ProductResponse> searchProducts(Long categoryId, BigDecimal minPrice, BigDecimal maxPrice,
                                                String keyword, Pageable pageable) {
        Page<Product> products = productRepository.searchProducts(
                ProductStatus.ACTIVE, categoryId, minPrice, maxPrice, keyword, pageable);
        return products.map(p -> ProductMapper.toResponse(p, reviewRepository.findAverageRatingByProductId(p.getId())));
    }

    @Override
    public ProductDetailResponse getProductBySlug(String slug) {
        Product product = productRepository.findBySlug(slug)
                .orElseThrow(() -> new ProductNotFoundException("Product not found: " + slug));
        Double avgRating = reviewRepository.findAverageRatingByProductId(product.getId());
        long reviewCount = product.getId() != null ? reviewRepository.findByProductIdAndApprovedTrue(
                product.getId(), org.springframework.data.domain.Pageable.unpaged()).getTotalElements() : 0;
        return ProductMapper.toDetailResponse(product, avgRating, reviewCount);
    }

    @Override
    public ProductDetailResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found: " + id));
        Double avgRating = reviewRepository.findAverageRatingByProductId(product.getId());
        long reviewCount = reviewRepository.findByProductIdAndApprovedTrue(
                product.getId(), org.springframework.data.domain.Pageable.unpaged()).getTotalElements();
        return ProductMapper.toDetailResponse(product, avgRating, reviewCount);
    }

    @Override
    public Page<ProductResponse> adminSearchProducts(String keyword, Long categoryId,
                                                     ProductStatus status, Pageable pageable) {
        Page<Product> products = productRepository.adminSearchProducts(status, categoryId, keyword, pageable);
        return products.map(p -> ProductMapper.toResponse(p, reviewRepository.findAverageRatingByProductId(p.getId())));
    }

    @Override
    @Transactional
    public ProductDetailResponse createProduct(ProductRequest request) {
        if (productRepository.existsBySlug(request.getSlug())) {
            throw new IllegalArgumentException("Product slug already exists: " + request.getSlug());
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));

        Brand brand = request.getBrandId() != null
                ? brandRepository.findById(request.getBrandId())
                  .orElseThrow(() -> new IllegalArgumentException("Brand not found"))
                : null;

        Product product = Product.builder()
                .name(request.getName())
                .slug(request.getSlug())
                .category(category)
                .brand(brand)
                .shortDescription(request.getShortDescription())
                .description(request.getDescription())
                .seoTitle(request.getSeoTitle())
                .seoDescription(request.getSeoDescription())
                .featured(request.isFeatured())
                .newArrival(request.isNewArrival())
                .bestSeller(request.isBestSeller())
                .status(request.getStatus() != null ? request.getStatus() : ProductStatus.DRAFT)
                .build();

        product = productRepository.save(product);
        saveVariants(product, request.getVariants());
        saveImages(product, request.getImageUrls());

        return ProductMapper.toDetailResponse(product, null, 0L);
    }

    @Override
    @Transactional
    public ProductDetailResponse updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found: " + id));

        if (request.getCategoryId() != null) {
            product.setCategory(categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new IllegalArgumentException("Category not found")));
        }
        if (request.getBrandId() != null) {
            product.setBrand(brandRepository.findById(request.getBrandId())
                    .orElseThrow(() -> new IllegalArgumentException("Brand not found")));
        }

        product.setName(request.getName());
        product.setShortDescription(request.getShortDescription());
        product.setDescription(request.getDescription());
        product.setSeoTitle(request.getSeoTitle());
        product.setSeoDescription(request.getSeoDescription());
        product.setFeatured(request.isFeatured());
        product.setNewArrival(request.isNewArrival());
        product.setBestSeller(request.isBestSeller());
        if (request.getStatus() != null) {
            product.setStatus(request.getStatus());
        }

        if (request.getVariants() != null) {
            for (ProductVariantRequest vr : request.getVariants()) {
                if (vr.getId() != null) {
                    ProductVariant existing = productVariantRepository.findById(vr.getId())
                            .orElseThrow(() -> new IllegalArgumentException("Variant not found: " + vr.getId()));

                    int oldStock = existing.getStockQuantity() != null ? existing.getStockQuantity() : 0;
                    int newStock = vr.getStockQuantity() != null ? vr.getStockQuantity() : 0;
                    int delta = newStock - oldStock;
                    if (delta != 0) {
                        inventoryRepository.findByVariantId(existing.getId()).ifPresent(inv ->
                                inv.setAvailableQuantity(Math.max(0, inv.getAvailableQuantity() + delta)));
                    }

                    existing.setSize(vr.getSize());
                    existing.setColor(vr.getColor());
                    existing.setMrp(vr.getMrp());
                    existing.setSellingPrice(vr.getSellingPrice());
                    existing.setStockQuantity(newStock);
                    existing.setBarcode(vr.getBarcode());
                    existing.setWeight(vr.getWeight());
                    existing.setActive(vr.isActive());
                } else {
                    saveVariant(product, vr);
                }
            }
        }

        return ProductMapper.toDetailResponse(product, null, 0L);
    }

    @Override
    @Transactional
    public void archiveProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found: " + id));
        product.setStatus(ProductStatus.ARCHIVED);
    }

    private void saveVariants(Product product, List<ProductVariantRequest> variantRequests) {
        if (variantRequests == null) return;
        for (ProductVariantRequest vr : variantRequests) {
            saveVariant(product, vr);
        }
    }

    private void saveVariant(Product product, ProductVariantRequest vr) {
        if (productVariantRepository.existsBySku(vr.getSku())) {
            throw new IllegalArgumentException("SKU already exists: " + vr.getSku());
        }
        int initialStock = vr.getStockQuantity() != null ? vr.getStockQuantity() : 0;
        ProductVariant variant = ProductVariant.builder()
                .product(product)
                .sku(vr.getSku())
                .size(vr.getSize())
                .color(vr.getColor())
                .mrp(vr.getMrp())
                .sellingPrice(vr.getSellingPrice())
                .stockQuantity(initialStock)
                .barcode(vr.getBarcode())
                .weight(vr.getWeight())
                .active(vr.isActive())
                .build();
        variant = productVariantRepository.save(variant);

        inventoryRepository.save(Inventory.builder()
                .variant(variant)
                .availableQuantity(initialStock)
                .reservedQuantity(0)
                .build());
    }

    private void saveImages(Product product, List<String> imageUrls) {
        if (imageUrls == null) return;
        List<ProductImage> images = new ArrayList<>();
        int order = 0;
        for (String url : imageUrls) {
            images.add(ProductImage.builder()
                    .product(product)
                    .imageUrl(url)
                    .displayOrder(order++)
                    .build());
        }
        productImageRepository.saveAll(images);
    }
}