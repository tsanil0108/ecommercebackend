package com.ecommerce.controller;

import com.ecommerce.dto.request.CreateOrderRequest;
import com.ecommerce.dto.request.OrderStatusRequest;
import com.ecommerce.security.CurrentUser;
import com.ecommerce.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final CurrentUser currentUser;

    @PostMapping("/api/orders")
    public ResponseEntity<?> create(Authentication auth, @Valid @RequestBody CreateOrderRequest request) {
        return ResponseEntity.ok(orderService.createOrder(currentUser.id(auth), request));
    }

    @GetMapping("/api/orders/{id}")
    public ResponseEntity<?> get(Authentication auth, @PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrder(currentUser.id(auth), id));
    }

    @GetMapping("/api/orders")
    public ResponseEntity<?> myOrders(Authentication auth, Pageable pageable) {
        return ResponseEntity.ok(orderService.getUserOrders(currentUser.id(auth), pageable));
    }

    @PostMapping("/api/orders/{id}/cancel")
    public ResponseEntity<?> cancel(Authentication auth, @PathVariable Long id) {
        orderService.cancelOrder(currentUser.id(auth), id);
        return ResponseEntity.noContent().build();
    }

    // ---- Admin ----
    @GetMapping("/api/admin/orders")
    public ResponseEntity<?> allOrders(Pageable pageable) {
        return ResponseEntity.ok(orderService.getAllOrders(pageable));
    }

    @PatchMapping("/api/admin/orders/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @Valid @RequestBody OrderStatusRequest request) {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, request));
    }
}