package com.ecommerce.service;

import com.ecommerce.dto.response.CategoryResponse;

public interface WishlistService {
    java.util.List<com.ecommerce.dto.response.ProductResponse> getWishlist(Long userId);
    void addToWishlist(Long userId, Long productId);
    void removeFromWishlist(Long userId, Long productId);
}