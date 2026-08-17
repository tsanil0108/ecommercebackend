package com.ecommerce.controller;

import com.ecommerce.security.CurrentUser;
import com.ecommerce.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistService wishlistService;

    private final CurrentUser currentUser;


    @GetMapping
    public ResponseEntity<?> get(
            Authentication authentication
    ) {

        Long userId =
                currentUser.id(
                        authentication
                );


        return ResponseEntity.ok(
                wishlistService.getWishlist(
                        userId
                )
        );
    }


    @PostMapping("/{productId}")
    public ResponseEntity<Void> add(
            Authentication authentication,

            @PathVariable
            Long productId
    ) {

        Long userId =
                currentUser.id(
                        authentication
                );


        wishlistService.addToWishlist(
                userId,
                productId
        );


        return ResponseEntity
                .ok()
                .build();
    }


    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> remove(
            Authentication authentication,

            @PathVariable
            Long productId
    ) {

        Long userId =
                currentUser.id(
                        authentication
                );


        wishlistService.removeFromWishlist(
                userId,
                productId
        );


        return ResponseEntity
                .noContent()
                .build();
    }
}