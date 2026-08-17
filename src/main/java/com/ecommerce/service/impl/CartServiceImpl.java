package com.ecommerce.service.impl;

import com.ecommerce.dto.request.AddCartItemRequest;
import com.ecommerce.dto.request.UpdateCartItemRequest;
import com.ecommerce.dto.response.CartResponse;

import com.ecommerce.entity.Cart;
import com.ecommerce.entity.CartItem;
import com.ecommerce.entity.ProductVariant;
import com.ecommerce.entity.User;

import com.ecommerce.exception.InsufficientStockException;
import com.ecommerce.exception.ResourceAccessDeniedException;

import com.ecommerce.mapper.CartMapper;

import com.ecommerce.repository.CartItemRepository;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.ProductVariantRepository;
import com.ecommerce.repository.UserRepository;

import com.ecommerce.service.CartService;

import jakarta.persistence.EntityManager;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;

    private final CartItemRepository cartItemRepository;

    private final ProductVariantRepository productVariantRepository;

    private final UserRepository userRepository;

    private final EntityManager entityManager;


    // =====================================================
    // GET CART
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public CartResponse getCart(
            Long userId
    ) {

        Cart cart =
                getOrCreateCart(
                        userId
                );


        /*
         * Transaction open rehne ke wajah se
         * lazy cart.items mapping safe hai.
         */

        return CartMapper.toResponse(
                cart
        );
    }


    // =====================================================
    // ADD ITEM
    // =====================================================

    @Override
    @Transactional
    public CartResponse addItem(
            Long userId,
            AddCartItemRequest request
    ) {

        // ---------------------------------------------
        // VALIDATE REQUEST
        // ---------------------------------------------

        if (
                request.getVariantId() == null
        ) {
            throw new IllegalArgumentException(
                    "Variant ID is required"
            );
        }


        if (
                request.getQuantity() == null ||
                        request.getQuantity() <= 0
        ) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than 0"
            );
        }


        // ---------------------------------------------
        // CART
        // ---------------------------------------------

        Cart cart =
                getOrCreateCart(
                        userId
                );


        // ---------------------------------------------
        // VARIANT
        // ---------------------------------------------

        ProductVariant variant =
                productVariantRepository
                        .findById(
                                request.getVariantId()
                        )
                        .orElseThrow(
                                () ->
                                        new IllegalArgumentException(
                                                "Variant not found: "
                                                        + request.getVariantId()
                                        )
                        );


        // ---------------------------------------------
        // ACTIVE
        // ---------------------------------------------

        if (
                !variant.isActive()
        ) {
            throw new IllegalArgumentException(
                    "Selected product variant is inactive"
            );
        }


        int availableStock =
                variant.getStockQuantity() != null
                        ? variant.getStockQuantity()
                        : 0;


        // ---------------------------------------------
        // EXISTING ITEM
        // ---------------------------------------------

        CartItem item =
                cartItemRepository
                        .findByCartIdAndVariantId(
                                cart.getId(),
                                variant.getId()
                        )
                        .orElse(
                                null
                        );


        // ---------------------------------------------
        // NEW ITEM
        // ---------------------------------------------

        if (
                item == null
        ) {

            if (
                    availableStock <
                            request.getQuantity()
            ) {

                throw new InsufficientStockException(
                        "Only "
                                + availableStock
                                + " item(s) available in stock"
                );
            }


            item =
                    CartItem
                            .builder()

                            .cart(
                                    cart
                            )

                            .variant(
                                    variant
                            )

                            .quantity(
                                    request.getQuantity()
                            )

                            .build();


            cartItemRepository.save(
                    item
            );

        } else {

            // -----------------------------------------
            // EXISTING ITEM QUANTITY
            // -----------------------------------------

            int currentQuantity =
                    item.getQuantity() != null
                            ? item.getQuantity()
                            : 0;


            int newQuantity =
                    currentQuantity +
                            request.getQuantity();


            if (
                    availableStock <
                            newQuantity
            ) {

                throw new InsufficientStockException(
                        "Only "
                                + availableStock
                                + " item(s) available in stock"
                );
            }


            item.setQuantity(
                    newQuantity
            );


            cartItemRepository.save(
                    item
            );
        }


        /*
         * IMPORTANT FIX:
         *
         * Cart entity same persistence context mein pehle se
         * loaded ho sakta hai aur cart.items collection stale
         * reh sakti hai.
         *
         * Flush + clear karke fresh DB cart load karenge.
         */

        entityManager.flush();

        entityManager.clear();


        return loadFreshCartResponse(
                userId
        );
    }


    // =====================================================
    // UPDATE ITEM
    // =====================================================

    @Override
    @Transactional
    public CartResponse updateItem(
            Long userId,
            Long cartItemId,
            UpdateCartItemRequest request
    ) {

        if (
                request.getQuantity() == null
        ) {

            throw new IllegalArgumentException(
                    "Quantity is required"
            );
        }


        Cart cart =
                getOrCreateCart(
                        userId
                );


        CartItem item =
                cartItemRepository
                        .findById(
                                cartItemId
                        )
                        .orElseThrow(
                                () ->
                                        new IllegalArgumentException(
                                                "Cart item not found: "
                                                        + cartItemId
                                        )
                        );


        // ---------------------------------------------
        // OWNER CHECK
        // ---------------------------------------------

        if (
                item.getCart() == null ||
                        !item
                                .getCart()
                                .getId()
                                .equals(
                                        cart.getId()
                                )
        ) {

            throw new ResourceAccessDeniedException(
                    "Cart item does not belong to this user"
            );
        }


        // ---------------------------------------------
        // REMOVE IF ZERO
        // ---------------------------------------------

        if (
                request.getQuantity() <= 0
        ) {

            cartItemRepository.delete(
                    item
            );


            entityManager.flush();

            entityManager.clear();


            return loadFreshCartResponse(
                    userId
            );
        }


        ProductVariant variant =
                item.getVariant();


        if (
                variant == null
        ) {

            throw new IllegalArgumentException(
                    "Cart item product variant not found"
            );
        }


        int availableStock =
                variant.getStockQuantity() != null
                        ? variant.getStockQuantity()
                        : 0;


        if (
                request.getQuantity() >
                        availableStock
        ) {

            throw new InsufficientStockException(
                    "Only "
                            + availableStock
                            + " item(s) available in stock"
            );
        }


        item.setQuantity(
                request.getQuantity()
        );


        cartItemRepository.save(
                item
        );


        entityManager.flush();

        entityManager.clear();


        return loadFreshCartResponse(
                userId
        );
    }


    // =====================================================
    // REMOVE ITEM
    // =====================================================

    @Override
    @Transactional
    public CartResponse removeItem(
            Long userId,
            Long cartItemId
    ) {

        Cart cart =
                getOrCreateCart(
                        userId
                );


        CartItem item =
                cartItemRepository
                        .findById(
                                cartItemId
                        )
                        .orElseThrow(
                                () ->
                                        new IllegalArgumentException(
                                                "Cart item not found: "
                                                        + cartItemId
                                        )
                        );


        // ---------------------------------------------
        // OWNER CHECK
        // ---------------------------------------------

        if (
                item.getCart() == null ||
                        !item
                                .getCart()
                                .getId()
                                .equals(
                                        cart.getId()
                                )
        ) {

            throw new ResourceAccessDeniedException(
                    "Cart item does not belong to this user"
            );
        }


        cartItemRepository.delete(
                item
        );


        entityManager.flush();

        entityManager.clear();


        return loadFreshCartResponse(
                userId
        );
    }


    // =====================================================
    // CLEAR CART
    // =====================================================

    @Override
    @Transactional
    public void clearCart(
            Long userId
    ) {

        Cart cart =
                getOrCreateCart(
                        userId
                );


        cartItemRepository.deleteByCartId(
                cart.getId()
        );


        entityManager.flush();

        entityManager.clear();
    }


    // =====================================================
    // FRESH CART
    // =====================================================

    private CartResponse loadFreshCartResponse(
            Long userId
    ) {

        Cart freshCart =
                cartRepository
                        .findByUserId(
                                userId
                        )
                        .orElseThrow(
                                () ->
                                        new IllegalArgumentException(
                                                "Cart not found for user: "
                                                        + userId
                                        )
                        );


        return CartMapper.toResponse(
                freshCart
        );
    }


    // =====================================================
    // GET OR CREATE CART
    // =====================================================

    private Cart getOrCreateCart(
            Long userId
    ) {

        return cartRepository
                .findByUserId(
                        userId
                )
                .orElseGet(
                        () -> {

                            User user =
                                    userRepository
                                            .findById(
                                                    userId
                                            )
                                            .orElseThrow(
                                                    () ->
                                                            new IllegalArgumentException(
                                                                    "User not found: "
                                                                            + userId
                                                            )
                                            );


                            Cart cart =
                                    Cart
                                            .builder()

                                            .user(
                                                    user
                                            )

                                            .build();


                            return cartRepository.save(
                                    cart
                            );
                        }
                );
    }
}