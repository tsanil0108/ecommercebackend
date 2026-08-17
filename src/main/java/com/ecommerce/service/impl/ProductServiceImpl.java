package com.ecommerce.service.impl;

import com.ecommerce.dto.request.ProductRequest;
import com.ecommerce.dto.request.ProductVariantRequest;
import com.ecommerce.dto.response.ProductDetailResponse;
import com.ecommerce.dto.response.ProductResponse;
import com.ecommerce.entity.Brand;
import com.ecommerce.entity.Category;
import com.ecommerce.entity.Inventory;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.ProductImage;
import com.ecommerce.entity.ProductVariant;
import com.ecommerce.enums.ProductStatus;
import com.ecommerce.exception.ProductNotFoundException;
import com.ecommerce.mapper.ProductMapper;
import com.ecommerce.repository.BrandRepository;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.repository.InventoryRepository;
import com.ecommerce.repository.ProductImageRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.ProductVariantRepository;
import com.ecommerce.repository.ReviewRepository;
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


    // =====================================================
    // CUSTOMER PRODUCT SEARCH
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> searchProducts(
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String keyword,
            Pageable pageable
    ) {

        /*
         * IMPORTANT:
         *
         * PostgreSQL + Hibernate mein nullable keyword ke saath
         * LOWER(:keyword) kabhi-kabhi bytea infer ho raha tha.
         *
         * Isliye null repository mein nahi bhejenge.
         */

        String safeKeyword =
                keyword == null
                        ? ""
                        : keyword.trim();


        Page<Product> products =
                productRepository.searchProducts(
                        ProductStatus.ACTIVE,
                        categoryId,
                        minPrice,
                        maxPrice,
                        safeKeyword,
                        pageable
                );


        return products.map(
                product ->
                        ProductMapper.toResponse(
                                product,
                                reviewRepository
                                        .findAverageRatingByProductId(
                                                product.getId()
                                        )
                        )
        );
    }


    // =====================================================
    // GET PRODUCT BY SLUG
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public ProductDetailResponse getProductBySlug(
            String slug
    ) {

        Product product =
                productRepository
                        .findBySlug(slug)
                        .orElseThrow(
                                () ->
                                        new ProductNotFoundException(
                                                "Product not found: " + slug
                                        )
                        );


        Double avgRating =
                reviewRepository
                        .findAverageRatingByProductId(
                                product.getId()
                        );


        long reviewCount =
                product.getId() != null
                        ? reviewRepository
                          .findByProductIdAndApprovedTrue(
                                  product.getId(),
                                  Pageable.unpaged()
                          )
                          .getTotalElements()
                        : 0;


        return ProductMapper.toDetailResponse(
                product,
                avgRating,
                reviewCount
        );
    }


    // =====================================================
    // GET PRODUCT BY ID
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public ProductDetailResponse getProductById(
            Long id
    ) {

        Product product =
                productRepository
                        .findById(id)
                        .orElseThrow(
                                () ->
                                        new ProductNotFoundException(
                                                "Product not found: " + id
                                        )
                        );


        Double avgRating =
                reviewRepository
                        .findAverageRatingByProductId(
                                product.getId()
                        );


        long reviewCount =
                reviewRepository
                        .findByProductIdAndApprovedTrue(
                                product.getId(),
                                Pageable.unpaged()
                        )
                        .getTotalElements();


        return ProductMapper.toDetailResponse(
                product,
                avgRating,
                reviewCount
        );
    }


    // =====================================================
    // ADMIN PRODUCT SEARCH
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> adminSearchProducts(
            String keyword,
            Long categoryId,
            ProductStatus status,
            Pageable pageable
    ) {

        /*
         * Same PostgreSQL fix:
         *
         * null keyword repository mein nahi jayega.
         */

        String safeKeyword =
                keyword == null
                        ? ""
                        : keyword.trim();


        Page<Product> products =
                productRepository
                        .adminSearchProducts(
                                status,
                                categoryId,
                                safeKeyword,
                                pageable
                        );


        return products.map(
                product ->
                        ProductMapper.toResponse(
                                product,
                                reviewRepository
                                        .findAverageRatingByProductId(
                                                product.getId()
                                        )
                        )
        );
    }


    // =====================================================
    // CREATE PRODUCT
    // =====================================================

    @Override
    @Transactional
    public ProductDetailResponse createProduct(
            ProductRequest request
    ) {

        // ---------------------------------------------
        // SLUG DUPLICATE CHECK
        // ---------------------------------------------

        if (
                productRepository.existsBySlug(
                        request.getSlug()
                )
        ) {

            throw new IllegalArgumentException(
                    "Product slug already exists: "
                            + request.getSlug()
            );
        }


        // ---------------------------------------------
        // CATEGORY
        // ---------------------------------------------

        if (
                request.getCategoryId() == null
        ) {

            throw new IllegalArgumentException(
                    "Product category is required"
            );
        }


        Category category =
                categoryRepository
                        .findById(
                                request.getCategoryId()
                        )
                        .orElseThrow(
                                () ->
                                        new IllegalArgumentException(
                                                "Category not found"
                                        )
                        );


        // ---------------------------------------------
        // BRAND
        // ---------------------------------------------

        Brand brand = null;


        if (
                request.getBrandId() != null
        ) {

            brand =
                    brandRepository
                            .findById(
                                    request.getBrandId()
                            )
                            .orElseThrow(
                                    () ->
                                            new IllegalArgumentException(
                                                    "Brand not found"
                                            )
                            );
        }


        // ---------------------------------------------
        // PRODUCT
        // ---------------------------------------------

        Product product =
                Product.builder()

                        .name(
                                request.getName()
                        )

                        .slug(
                                request.getSlug()
                        )

                        .category(
                                category
                        )

                        .brand(
                                brand
                        )

                        .shortDescription(
                                request.getShortDescription()
                        )

                        .description(
                                request.getDescription()
                        )

                        .seoTitle(
                                request.getSeoTitle()
                        )

                        .seoDescription(
                                request.getSeoDescription()
                        )

                        .featured(
                                request.isFeatured()
                        )

                        .newArrival(
                                request.isNewArrival()
                        )

                        .bestSeller(
                                request.isBestSeller()
                        )

                        .status(
                                request.getStatus() != null
                                        ? request.getStatus()
                                        : ProductStatus.DRAFT
                        )

                        .build();


        product =
                productRepository.save(
                        product
                );


        // ---------------------------------------------
        // VARIANTS
        // ---------------------------------------------

        saveVariants(
                product,
                request.getVariants()
        );


        // ---------------------------------------------
        // IMAGES
        // ---------------------------------------------

        saveImages(
                product,
                request.getImageUrls()
        );


        // ---------------------------------------------
        // RESPONSE
        // ---------------------------------------------

        return ProductMapper.toDetailResponse(
                product,
                null,
                0L
        );
    }


    // =====================================================
    // UPDATE PRODUCT
    // =====================================================

    @Override
    @Transactional
    public ProductDetailResponse updateProduct(
            Long id,
            ProductRequest request
    ) {

        Product product =
                productRepository
                        .findById(id)
                        .orElseThrow(
                                () ->
                                        new ProductNotFoundException(
                                                "Product not found: " + id
                                        )
                        );


        // =================================================
        // SLUG
        // =================================================

        if (
                request.getSlug() != null &&
                        !request
                                .getSlug()
                                .equals(
                                        product.getSlug()
                                )
        ) {

            if (
                    productRepository.existsBySlug(
                            request.getSlug()
                    )
            ) {

                throw new IllegalArgumentException(
                        "Product slug already exists: "
                                + request.getSlug()
                );
            }


            product.setSlug(
                    request.getSlug()
            );
        }


        // =================================================
        // CATEGORY
        // =================================================

        if (
                request.getCategoryId() != null
        ) {

            Category category =
                    categoryRepository
                            .findById(
                                    request.getCategoryId()
                            )
                            .orElseThrow(
                                    () ->
                                            new IllegalArgumentException(
                                                    "Category not found"
                                            )
                            );


            product.setCategory(
                    category
            );
        }


        // =================================================
        // BRAND
        // =================================================

        if (
                request.getBrandId() != null
        ) {

            Brand brand =
                    brandRepository
                            .findById(
                                    request.getBrandId()
                            )
                            .orElseThrow(
                                    () ->
                                            new IllegalArgumentException(
                                                    "Brand not found"
                                            )
                            );


            product.setBrand(
                    brand
            );

        } else {

            /*
             * Frontend brandId null bhej raha hai to
             * brand remove bhi ho sake.
             */

            product.setBrand(
                    null
            );
        }


        // =================================================
        // BASIC DETAILS
        // =================================================

        product.setName(
                request.getName()
        );

        product.setShortDescription(
                request.getShortDescription()
        );

        product.setDescription(
                request.getDescription()
        );

        product.setSeoTitle(
                request.getSeoTitle()
        );

        product.setSeoDescription(
                request.getSeoDescription()
        );


        // =================================================
        // FLAGS
        // =================================================

        product.setFeatured(
                request.isFeatured()
        );

        product.setNewArrival(
                request.isNewArrival()
        );

        product.setBestSeller(
                request.isBestSeller()
        );


        // =================================================
        // STATUS
        // =================================================

        if (
                request.getStatus() != null
        ) {

            product.setStatus(
                    request.getStatus()
            );
        }


        // =================================================
        // VARIANTS
        // =================================================

        if (
                request.getVariants() != null
        ) {

            for (
                    ProductVariantRequest variantRequest
                    : request.getVariants()
            ) {

                // -----------------------------------------
                // EXISTING VARIANT
                // -----------------------------------------

                if (
                        variantRequest.getId() != null
                ) {

                    ProductVariant existing =
                            productVariantRepository
                                    .findById(
                                            variantRequest.getId()
                                    )
                                    .orElseThrow(
                                            () ->
                                                    new IllegalArgumentException(
                                                            "Variant not found: "
                                                                    + variantRequest.getId()
                                                    )
                                    );


                    /*
                     * Security/data integrity:
                     * kisi aur product ki variant ko
                     * accidentally update mat hone do.
                     */

                    if (
                            existing.getProduct() == null ||
                                    !existing
                                            .getProduct()
                                            .getId()
                                            .equals(
                                                    product.getId()
                                            )
                    ) {

                        throw new IllegalArgumentException(
                                "Variant does not belong to this product"
                        );
                    }


                    int oldStock =
                            existing.getStockQuantity() != null
                                    ? existing.getStockQuantity()
                                    : 0;


                    int newStock =
                            variantRequest.getStockQuantity() != null
                                    ? variantRequest.getStockQuantity()
                                    : 0;


                    int delta =
                            newStock -
                                    oldStock;


                    // -------------------------------------
                    // INVENTORY ADJUSTMENT
                    // -------------------------------------

                    if (
                            delta != 0
                    ) {

                        inventoryRepository
                                .findByVariantId(
                                        existing.getId()
                                )
                                .ifPresent(
                                        inventory -> {

                                            int currentAvailable =
                                                    inventory.getAvailableQuantity() != null
                                                            ? inventory.getAvailableQuantity()
                                                            : 0;


                                            inventory.setAvailableQuantity(
                                                    Math.max(
                                                            0,
                                                            currentAvailable
                                                                    + delta
                                                    )
                                            );
                                        }
                                );
                    }


                    // -------------------------------------
                    // VARIANT DETAILS
                    // -------------------------------------

                    existing.setSize(
                            variantRequest.getSize()
                    );

                    existing.setColor(
                            variantRequest.getColor()
                    );

                    existing.setMrp(
                            variantRequest.getMrp()
                    );

                    existing.setSellingPrice(
                            variantRequest.getSellingPrice()
                    );

                    existing.setStockQuantity(
                            newStock
                    );

                    existing.setBarcode(
                            variantRequest.getBarcode()
                    );

                    existing.setWeight(
                            variantRequest.getWeight()
                    );

                    existing.setActive(
                            variantRequest.isActive()
                    );


                    productVariantRepository.save(
                            existing
                    );

                } else {

                    // -------------------------------------
                    // NEW VARIANT
                    // -------------------------------------

                    saveVariant(
                            product,
                            variantRequest
                    );
                }
            }
        }


        // =================================================
        // SAVE PRODUCT
        // =================================================

        Product savedProduct =
                productRepository.save(
                        product
                );


        /*
         * IMPORTANT:
         *
         * Images update intentionally yahan automatically
         * replace nahi kar raha hoon because tumhare current
         * ProductImageRepository ka delete-by-product method
         * abhi confirm nahi hai.
         *
         * CREATE mein images properly save ho rahi hain.
         */


        // =================================================
        // RESPONSE
        // =================================================

        Double avgRating =
                reviewRepository
                        .findAverageRatingByProductId(
                                savedProduct.getId()
                        );


        long reviewCount =
                reviewRepository
                        .findByProductIdAndApprovedTrue(
                                savedProduct.getId(),
                                Pageable.unpaged()
                        )
                        .getTotalElements();


        return ProductMapper.toDetailResponse(
                savedProduct,
                avgRating,
                reviewCount
        );
    }


    // =====================================================
    // ARCHIVE PRODUCT
    // =====================================================

    @Override
    @Transactional
    public void archiveProduct(
            Long id
    ) {

        Product product =
                productRepository
                        .findById(id)
                        .orElseThrow(
                                () ->
                                        new ProductNotFoundException(
                                                "Product not found: " + id
                                        )
                        );


        product.setStatus(
                ProductStatus.ARCHIVED
        );


        productRepository.save(
                product
        );
    }


    // =====================================================
    // SAVE VARIANTS
    // =====================================================

    private void saveVariants(
            Product product,
            List<ProductVariantRequest> variantRequests
    ) {

        if (
                variantRequests == null ||
                        variantRequests.isEmpty()
        ) {
            return;
        }


        for (
                ProductVariantRequest variantRequest
                : variantRequests
        ) {

            saveVariant(
                    product,
                    variantRequest
            );
        }
    }


    // =====================================================
    // SAVE SINGLE VARIANT
    // =====================================================

    private void saveVariant(
            Product product,
            ProductVariantRequest variantRequest
    ) {

        // ---------------------------------------------
        // SKU
        // ---------------------------------------------

        if (
                variantRequest.getSku() == null ||
                        variantRequest.getSku().isBlank()
        ) {

            throw new IllegalArgumentException(
                    "Variant SKU is required"
            );
        }


        if (
                productVariantRepository.existsBySku(
                        variantRequest.getSku()
                )
        ) {

            throw new IllegalArgumentException(
                    "SKU already exists: "
                            + variantRequest.getSku()
            );
        }


        // ---------------------------------------------
        // STOCK
        // ---------------------------------------------

        int initialStock =
                variantRequest.getStockQuantity() != null
                        ? variantRequest.getStockQuantity()
                        : 0;


        if (
                initialStock < 0
        ) {

            throw new IllegalArgumentException(
                    "Stock quantity cannot be negative"
            );
        }


        // ---------------------------------------------
        // PRICE
        // ---------------------------------------------

        if (
                variantRequest.getMrp() == null ||
                        variantRequest.getMrp()
                                .compareTo(
                                        BigDecimal.ZERO
                                ) <= 0
        ) {

            throw new IllegalArgumentException(
                    "Variant MRP must be greater than 0"
            );
        }


        if (
                variantRequest.getSellingPrice() == null ||
                        variantRequest
                                .getSellingPrice()
                                .compareTo(
                                        BigDecimal.ZERO
                                ) <= 0
        ) {

            throw new IllegalArgumentException(
                    "Variant selling price must be greater than 0"
            );
        }


        if (
                variantRequest
                        .getSellingPrice()
                        .compareTo(
                                variantRequest.getMrp()
                        ) > 0
        ) {

            throw new IllegalArgumentException(
                    "Selling price cannot exceed MRP"
            );
        }


        // ---------------------------------------------
        // VARIANT
        // ---------------------------------------------

        ProductVariant variant =
                ProductVariant
                        .builder()

                        .product(
                                product
                        )

                        .sku(
                                variantRequest.getSku()
                        )

                        .size(
                                variantRequest.getSize()
                        )

                        .color(
                                variantRequest.getColor()
                        )

                        .mrp(
                                variantRequest.getMrp()
                        )

                        .sellingPrice(
                                variantRequest.getSellingPrice()
                        )

                        .stockQuantity(
                                initialStock
                        )

                        .barcode(
                                variantRequest.getBarcode()
                        )

                        .weight(
                                variantRequest.getWeight()
                        )

                        .active(
                                variantRequest.isActive()
                        )

                        .build();


        variant =
                productVariantRepository.save(
                        variant
                );


        // ---------------------------------------------
        // INVENTORY
        // ---------------------------------------------

        Inventory inventory =
                Inventory
                        .builder()

                        .variant(
                                variant
                        )

                        .availableQuantity(
                                initialStock
                        )

                        .reservedQuantity(
                                0
                        )

                        .build();


        inventoryRepository.save(
                inventory
        );
    }


    // =====================================================
    // SAVE PRODUCT IMAGES
    // =====================================================

    private void saveImages(
            Product product,
            List<String> imageUrls
    ) {

        if (
                imageUrls == null ||
                        imageUrls.isEmpty()
        ) {
            return;
        }


        // Backend upload maximum ke saath align
        if (
                imageUrls.size() > 10
        ) {

            throw new IllegalArgumentException(
                    "A product can have at most 10 images"
            );
        }


        List<ProductImage> images =
                new ArrayList<>();


        int order = 0;


        for (
                String url
                : imageUrls
        ) {

            if (
                    url == null ||
                            url.isBlank()
            ) {
                continue;
            }


            ProductImage image =
                    ProductImage
                            .builder()

                            .product(
                                    product
                            )

                            .imageUrl(
                                    url.trim()
                            )

                            .displayOrder(
                                    order++
                            )

                            .build();


            images.add(
                    image
            );
        }


        if (
                !images.isEmpty()
        ) {

            productImageRepository.saveAll(
                    images
            );
        }
    }
}