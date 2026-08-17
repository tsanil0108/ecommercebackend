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
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderService orderService;


    // =====================================================
    // ADMIN - LIST ALL ORDERS
    //
    // GET:
    // /api/admin/orders
    //
    // Example:
    // /api/admin/orders?page=0&size=20&sort=createdAt,desc
    // =====================================================

    @GetMapping
    public ResponseEntity<Page<OrderResponse>> getAllOrders(
            Pageable pageable
    ) {

        Page<OrderResponse> response =
                orderService.getAllOrders(
                        pageable
                );


        return ResponseEntity.ok(
                response
        );
    }


    // =====================================================
    // ADMIN - ORDER DETAIL
    //
    // GET:
    // /api/admin/orders/{id}
    // =====================================================

    @GetMapping("/{id}")
    public ResponseEntity<OrderDetailResponse> getOrderById(
            @PathVariable Long id
    ) {

        OrderDetailResponse response =
                orderService.getOrderForAdmin(
                        id
                );


        return ResponseEntity.ok(
                response
        );
    }


    // =====================================================
    // ADMIN - UPDATE ORDER STATUS
    //
    // PATCH:
    // /api/admin/orders/{id}/status
    //
    // BODY:
    // {
    //   "status": "PACKED"
    // }
    // =====================================================

    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderDetailResponse> updateStatus(
            @PathVariable Long id,

            @Valid
            @RequestBody
            OrderStatusRequest request
    ) {

        OrderDetailResponse response =
                orderService.updateOrderStatus(
                        id,
                        request
                );


        return ResponseEntity.ok(
                response
        );
    }
}