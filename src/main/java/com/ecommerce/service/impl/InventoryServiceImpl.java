package com.ecommerce.service.impl;

import com.ecommerce.entity.Inventory;
import com.ecommerce.entity.ProductVariant;
import com.ecommerce.exception.InsufficientStockException;
import com.ecommerce.repository.InventoryRepository;
import com.ecommerce.repository.ProductVariantRepository;
import com.ecommerce.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final ProductVariantRepository productVariantRepository;
    private final InventoryRepository inventoryRepository;

    @Override
    @Transactional
    public void reserveStock(Long variantId, int quantity) {
        Inventory inventory = inventoryRepository.findByVariantId(variantId)
                .orElseThrow(() -> new IllegalArgumentException("Inventory not found for variant: " + variantId));
        ProductVariant variant = productVariantRepository.findById(variantId)
                .orElseThrow(() -> new IllegalArgumentException("Variant not found: " + variantId));

        if (inventory.getAvailableQuantity() < quantity || variant.getStockQuantity() < quantity) {
            throw new InsufficientStockException("Insufficient stock for selected size");
        }

        inventory.setAvailableQuantity(inventory.getAvailableQuantity() - quantity);
        inventory.setReservedQuantity(inventory.getReservedQuantity() + quantity);
        variant.setStockQuantity(variant.getStockQuantity() - quantity);
    }

    @Override
    @Transactional
    public void releaseStock(Long variantId, int quantity) {
        Inventory inventory = inventoryRepository.findByVariantId(variantId)
                .orElseThrow(() -> new IllegalArgumentException("Inventory not found for variant: " + variantId));
        ProductVariant variant = productVariantRepository.findById(variantId)
                .orElseThrow(() -> new IllegalArgumentException("Variant not found: " + variantId));

        inventory.setReservedQuantity(Math.max(0, inventory.getReservedQuantity() - quantity));
        inventory.setAvailableQuantity(inventory.getAvailableQuantity() + quantity);
        variant.setStockQuantity(variant.getStockQuantity() + quantity);
    }

    @Override
    @Transactional
    public void deductStock(Long variantId, int quantity) {
        Inventory inventory = inventoryRepository.findByVariantId(variantId)
                .orElseThrow(() -> new IllegalArgumentException("Inventory not found for variant: " + variantId));
        inventory.setReservedQuantity(Math.max(0, inventory.getReservedQuantity() - quantity));
    }

    @Override
    public boolean isInStock(Long variantId, int quantity) {
        ProductVariant variant = productVariantRepository.findById(variantId)
                .orElseThrow(() -> new IllegalArgumentException("Variant not found: " + variantId));
        return variant.isActive() && variant.getStockQuantity() >= quantity;
    }
}