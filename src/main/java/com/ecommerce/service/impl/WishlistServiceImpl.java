package com.ecommerce.service.impl;

import com.ecommerce.dto.response.ProductResponse;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.Wishlist;
import com.ecommerce.entity.WishlistItem;
import com.ecommerce.mapper.ProductMapper;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.repository.WishlistItemRepository;
import com.ecommerce.repository.WishlistRepository;
import com.ecommerce.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
@RequiredArgsConstructor
public class WishlistServiceImpl implements WishlistService {

    private final WishlistRepository wishlistRepository;

    private final WishlistItemRepository wishlistItemRepository;

    private final ProductRepository productRepository;

    private final UserRepository userRepository;


    // =====================================================
    // GET WISHLIST
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getWishlist(Long userId) {

        Wishlist wishlist =
                getOrCreateWishlist(userId);


        List<WishlistItem> items =
                wishlistItemRepository.findByWishlistId(
                        wishlist.getId()
                );


        return items
                .stream()

                .map(
                        WishlistItem::getProduct
                )

                .map(
                        ProductMapper::toResponse
                )

                .toList();
    }


    // =====================================================
    // ADD TO WISHLIST
    // =====================================================

    @Override
    @Transactional
    public void addToWishlist(
            Long userId,
            Long productId
    ) {

        Wishlist wishlist =
                getOrCreateWishlist(userId);


        boolean exists =
                wishlistItemRepository
                        .findByWishlistIdAndProductId(
                                wishlist.getId(),
                                productId
                        )
                        .isPresent();


        if (exists) {
            return;
        }


        Product product =
                productRepository
                        .findById(productId)
                        .orElseThrow(
                                () ->
                                        new IllegalArgumentException(
                                                "Product not found: "
                                                        + productId
                                        )
                        );


        WishlistItem item =
                WishlistItem
                        .builder()

                        .wishlist(
                                wishlist
                        )

                        .product(
                                product
                        )

                        .build();


        wishlistItemRepository.save(
                item
        );
    }


    // =====================================================
    // REMOVE FROM WISHLIST
    // =====================================================

    @Override
    @Transactional
    public void removeFromWishlist(
            Long userId,
            Long productId
    ) {

        Wishlist wishlist =
                getOrCreateWishlist(userId);


        wishlistItemRepository
                .deleteByWishlistIdAndProductId(
                        wishlist.getId(),
                        productId
                );
    }


    // =====================================================
    // GET OR CREATE WISHLIST
    // =====================================================

    private Wishlist getOrCreateWishlist(
            Long userId
    ) {

        return wishlistRepository
                .findByUserId(userId)
                .orElseGet(
                        () -> {

                            if (
                                    !userRepository
                                            .existsById(userId)
                            ) {
                                throw new IllegalArgumentException(
                                        "User not found: "
                                                + userId
                                );
                            }


                            return wishlistRepository.save(
                                    Wishlist
                                            .builder()

                                            .user(
                                                    userRepository
                                                            .getReferenceById(
                                                                    userId
                                                            )
                                            )

                                            .build()
                            );
                        }
                );
    }
}