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
    public ResponseEntity<?> get(Authentication auth) {
        return ResponseEntity.ok(wishlistService.getWishlist(currentUser.id(auth)));
    }

    @PostMapping("/{productId}")
    public ResponseEntity<?> add(Authentication auth, @PathVariable Long productId) {
        wishlistService.addToWishlist(currentUser.id(auth), productId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<?> remove(Authentication auth, @PathVariable Long productId) {
        wishlistService.removeFromWishlist(currentUser.id(auth), productId);
        return ResponseEntity.noContent().build();
    }
}