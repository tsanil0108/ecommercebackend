package com.ecommerce.controller;

import com.ecommerce.dto.request.OrderStatusRequest;
import com.ecommerce.dto.response.OrderDetailResponse;
import com.ecommerce.dto.response.OrderResponse;
import com.ecommerce.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/adminorder")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderService orderService;

    // GET /api/v1/adminorder?page=0&size=20&sort=createdAt,desc
    @GetMapping
    public ResponseEntity<Page<OrderResponse>> getAllOrders(Pageable pageable) {
        return ResponseEntity.ok(orderService.getAllOrders(pageable));
    }

    // GET /api/v1/adminorder/{id}
    // Note: admin ke liye OrderService me getOrder(userId, orderId) hai jo owner-check karta hai.
    // Admin ko kisi bhi order ki detail chahiye hoti hai, isliye ye OrderRepository.findById use karta hai
    // seedha — is method ke liye OrderService me ek overload add karna better hoga (neeche note dekho).
    @GetMapping("/{id}")
    public ResponseEntity<OrderDetailResponse> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderForAdmin(id));
    }

    // PATCH /api/v1/adminorder/{id}/status
    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderDetailResponse> updateStatus(@PathVariable Long id,
                                                            @Valid @RequestBody OrderStatusRequest request) {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, request));
    }
}