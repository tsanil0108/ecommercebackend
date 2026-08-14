package com.ecommerce.mapper;

import com.ecommerce.dto.response.CartItemResponse;
import com.ecommerce.dto.response.CartResponse;
import com.ecommerce.entity.Cart;
import com.ecommerce.entity.CartItem;
import com.ecommerce.entity.ProductImage;
import com.ecommerce.entity.ProductVariant;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class CartMapper {

    private CartMapper() {}

    public static CartResponse toResponse(Cart cart) {
        if (cart == null) return null;

        List<CartItemResponse> itemResponses = cart.getItems() == null
                ? Collections.emptyList()
                : cart.getItems().stream().map(CartMapper::toItemResponse).collect(Collectors.toList());

        BigDecimal subtotal = itemResponses.stream()
                .map(CartItemResponse::getLineTotal)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int totalItems = itemResponses.stream()
                .mapToInt(CartItemResponse::getQuantity)
                .sum();

        return CartResponse.builder()
                .id(cart.getId())
                .items(itemResponses)
                .subtotal(subtotal)
                .totalItems(totalItems)
                .build();
    }

    public static CartItemResponse toItemResponse(CartItem item) {
        if (item == null) return null;

        ProductVariant variant = item.getVariant();
        BigDecimal unitPrice = variant != null ? variant.getSellingPrice() : BigDecimal.ZERO;
        BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(item.getQuantity()));

        String imageUrl = null;
        if (variant != null && variant.getProduct() != null
                && variant.getProduct().getImages() != null
                && !variant.getProduct().getImages().isEmpty()) {
            imageUrl = variant.getProduct().getImages().stream()
                    .min((a, b) -> Integer.compare(a.getDisplayOrder(), b.getDisplayOrder()))
                    .map(ProductImage::getImageUrl)
                    .orElse(null);
        }

        return CartItemResponse.builder()
                .id(item.getId())
                .variantId(variant != null ? variant.getId() : null)
                .productId(variant != null && variant.getProduct() != null ? variant.getProduct().getId() : null)
                .productName(variant != null && variant.getProduct() != null ? variant.getProduct().getName() : null)
                .sku(variant != null ? variant.getSku() : null)
                .size(variant != null ? variant.getSize() : null)
                .color(variant != null ? variant.getColor() : null)
                .imageUrl(imageUrl)
                .unitPrice(unitPrice)
                .quantity(item.getQuantity())
                .lineTotal(lineTotal)
                .availableStock(variant != null ? variant.getStockQuantity() : 0)
                .build();
    }
}