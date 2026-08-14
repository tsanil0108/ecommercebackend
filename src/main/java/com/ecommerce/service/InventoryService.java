package com.ecommerce.service;

public interface InventoryService {
    void reserveStock(Long variantId, int quantity);
    void releaseStock(Long variantId, int quantity);
    void deductStock(Long variantId, int quantity);
    boolean isInStock(Long variantId, int quantity);
}