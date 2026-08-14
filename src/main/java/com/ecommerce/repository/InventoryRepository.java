package com.ecommerce.repository;

import com.ecommerce.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    Optional<Inventory> findByVariantId(Long variantId);

    List<Inventory> findByAvailableQuantityLessThanEqual(Integer threshold);

    List<Inventory> findByAvailableQuantity(Integer quantity);
}