package com.ecommerce.repository;

import com.ecommerce.entity.Product;
import com.ecommerce.entity.ProductVariant;
import com.ecommerce.enums.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface ProductRepository
        extends JpaRepository<Product, Long> {

    Optional<Product> findBySlug(
            String slug
    );

    boolean existsBySlug(
            String slug
    );

    Page<Product> findByStatus(
            ProductStatus status,
            Pageable pageable
    );

    Page<Product> findByCategoryIdAndStatus(
            Long categoryId,
            ProductStatus status,
            Pageable pageable
    );


    // =====================================================
    // CUSTOMER SEARCH
    // IMPORTANT:
    // keyword null nahi bhejna.
    // Service "" bhejega.
    // =====================================================

    @Query("""
        SELECT DISTINCT p
        FROM Product p
        JOIN p.variants v

        WHERE p.status = :status

          AND (
                :categoryId IS NULL
                OR p.category.id = :categoryId
          )

          AND (
                :minPrice IS NULL
                OR v.sellingPrice >= :minPrice
          )

          AND (
                :maxPrice IS NULL
                OR v.sellingPrice <= :maxPrice
          )

          AND (
                :keyword = ''
                OR LOWER(p.name)
                   LIKE CONCAT('%', LOWER(:keyword), '%')
          )
        """)
    Page<Product> searchProducts(
            @Param("status")
            ProductStatus status,

            @Param("categoryId")
            Long categoryId,

            @Param("minPrice")
            BigDecimal minPrice,

            @Param("maxPrice")
            BigDecimal maxPrice,

            @Param("keyword")
            String keyword,

            Pageable pageable
    );


    long countByStatus(
            ProductStatus status
    );


    // =====================================================
    // ADMIN SEARCH
    // =====================================================

    @Query("""
        SELECT DISTINCT p
        FROM Product p

        WHERE (
                :status IS NULL
                OR p.status = :status
        )

        AND (
                :categoryId IS NULL
                OR p.category.id = :categoryId
        )

        AND (
                :keyword = ''

                OR LOWER(p.name)
                   LIKE CONCAT('%', LOWER(:keyword), '%')

                OR EXISTS (
                    SELECT v.id
                    FROM ProductVariant v

                    WHERE v.product = p

                    AND LOWER(v.sku)
                        LIKE CONCAT('%', LOWER(:keyword), '%')
                )
        )
        """)
    Page<Product> adminSearchProducts(
            @Param("status")
            ProductStatus status,

            @Param("categoryId")
            Long categoryId,

            @Param("keyword")
            String keyword,

            Pageable pageable
    );
}