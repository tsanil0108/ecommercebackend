package com.ecommerce.repository;

import com.ecommerce.entity.Inventory;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;


public interface InventoryRepository
        extends JpaRepository<Inventory, Long> {

    // =====================================================
    // FIND INVENTORY BY VARIANT
    // =====================================================

    Optional<Inventory> findByVariantId(
            Long variantId
    );


    // =====================================================
    // LOW STOCK
    //
    // Example:
    // findByAvailableQuantityLessThanEqual(5)
    // =====================================================

    List<Inventory> findByAvailableQuantityLessThanEqual(
            Integer threshold
    );


    // =====================================================
    // EXACT AVAILABLE QUANTITY
    //
    // Example:
    // findByAvailableQuantity(0)
    // =====================================================

    List<Inventory> findByAvailableQuantity(
            Integer quantity
    );


    // =====================================================
    // OPTIONAL: COUNT LOW STOCK DIRECTLY
    //
    // Better for dashboard because DB only returns count,
    // not entire inventory rows.
    // =====================================================

    long countByAvailableQuantityLessThanEqual(
            Integer threshold
    );


    // =====================================================
    // OPTIONAL: COUNT EXACT STOCK
    //
    // Dashboard out-of-stock:
    // countByAvailableQuantity(0)
    // =====================================================

    long countByAvailableQuantity(
            Integer quantity
    );


    // =====================================================
    // OPTIONAL: TOTAL AVAILABLE INVENTORY
    // =====================================================

    @Query("""
        SELECT COALESCE(
            SUM(i.availableQuantity),
            0
        )
        FROM Inventory i
    """)
    Long sumAvailableQuantity();


    // =====================================================
    // OPTIONAL: LOW STOCK LIST ORDERED ASC
    // =====================================================

    @Query("""
        SELECT i
        FROM Inventory i
        WHERE i.availableQuantity <= :threshold
        ORDER BY i.availableQuantity ASC
    """)
    List<Inventory> findLowStockInventory(
            @Param("threshold")
            Integer threshold
    );
}