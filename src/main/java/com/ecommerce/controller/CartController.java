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

    @GetMapping
    public ResponseEntity<?> getCart(Authentication auth) {
        return ResponseEntity.ok(cartService.getCart(currentUser.id(auth)));
    }

    @PostMapping("/items")
    public ResponseEntity<?> addItem(Authentication auth, @Valid @RequestBody AddCartItemRequest request) {
        return ResponseEntity.ok(cartService.addItem(currentUser.id(auth), request));
    }

    @PutMapping("/items/{itemId}")
    public ResponseEntity<?> updateItem(Authentication auth, @PathVariable Long itemId,
                                        @Valid @RequestBody UpdateCartItemRequest request) {
        return ResponseEntity.ok(cartService.updateItem(currentUser.id(auth), itemId, request));
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<?> removeItem(Authentication auth, @PathVariable Long itemId) {
        return ResponseEntity.ok(cartService.removeItem(currentUser.id(auth), itemId));
    }

    @DeleteMapping
    public ResponseEntity<?> clear(Authentication auth) {
        cartService.clearCart(currentUser.id(auth));
        return ResponseEntity.noContent().build();
    }
}