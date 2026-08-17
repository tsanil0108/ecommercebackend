package com.ecommerce.controller;

import com.ecommerce.dto.request.AddCartItemRequest;
import com.ecommerce.dto.request.UpdateCartItemRequest;
import com.ecommerce.security.CurrentUser;
import com.ecommerce.service.CartService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    private final CurrentUser currentUser;


    // =====================================================
    // GET CART
    // =====================================================

    @GetMapping
    public ResponseEntity<?> getCart(
            Authentication authentication
    ) {

        Long userId =
                currentUser.id(
                        authentication
                );


        return ResponseEntity.ok(
                cartService.getCart(
                        userId
                )
        );
    }


    // =====================================================
    // ADD
    // =====================================================

    @PostMapping("/items")
    public ResponseEntity<?> addItem(
            Authentication authentication,
            @Valid
            @RequestBody
            AddCartItemRequest request
    ) {

        Long userId =
                currentUser.id(
                        authentication
                );


        return ResponseEntity.ok(
                cartService.addItem(
                        userId,
                        request
                )
        );
    }


    // =====================================================
    // UPDATE
    // =====================================================

    @PutMapping("/items/{itemId}")
    public ResponseEntity<?> updateItem(
            Authentication authentication,

            @PathVariable
            Long itemId,

            @Valid
            @RequestBody
            UpdateCartItemRequest request
    ) {

        Long userId =
                currentUser.id(
                        authentication
                );


        return ResponseEntity.ok(
                cartService.updateItem(
                        userId,
                        itemId,
                        request
                )
        );
    }


    // =====================================================
    // REMOVE
    // =====================================================

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<?> removeItem(
            Authentication authentication,

            @PathVariable
            Long itemId
    ) {

        Long userId =
                currentUser.id(
                        authentication
                );


        return ResponseEntity.ok(
                cartService.removeItem(
                        userId,
                        itemId
                )
        );
    }


    // =====================================================
    // CLEAR
    // =====================================================

    @DeleteMapping
    public ResponseEntity<Void> clear(
            Authentication authentication
    ) {

        Long userId =
                currentUser.id(
                        authentication
                );


        cartService.clearCart(
                userId
        );


        return ResponseEntity
                .noContent()
                .build();
    }
}