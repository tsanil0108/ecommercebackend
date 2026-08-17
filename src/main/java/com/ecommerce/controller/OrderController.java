package com.ecommerce.controller;

import com.ecommerce.dto.request.CreateOrderRequest;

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
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    private final CurrentUser currentUser;


    // =====================================================
    // CUSTOMER - CREATE ORDER
    //
    // POST /api/orders
    // =====================================================

    @PostMapping
    public ResponseEntity<?> create(
            Authentication authentication,

            @Valid
            @RequestBody
            CreateOrderRequest request
    ) {

        Long userId =
                currentUser.id(
                        authentication
                );


        return ResponseEntity.ok(
                orderService.createOrder(
                        userId,
                        request
                )
        );
    }


    // =====================================================
    // CUSTOMER - MY ORDERS
    //
    // GET /api/orders
    // =====================================================

    @GetMapping
    public ResponseEntity<?> myOrders(
            Authentication authentication,

            Pageable pageable
    ) {

        Long userId =
                currentUser.id(
                        authentication
                );


        return ResponseEntity.ok(
                orderService.getUserOrders(
                        userId,
                        pageable
                )
        );
    }


    // =====================================================
    // CUSTOMER - ORDER DETAIL
    //
    // GET /api/orders/{id}
    // =====================================================

    @GetMapping("/{id}")
    public ResponseEntity<?> get(
            Authentication authentication,

            @PathVariable Long id
    ) {

        Long userId =
                currentUser.id(
                        authentication
                );


        return ResponseEntity.ok(
                orderService.getOrder(
                        userId,
                        id
                )
        );
    }


    // =====================================================
    // CUSTOMER - CANCEL ORDER
    //
    // POST /api/orders/{id}/cancel
    // =====================================================

    @PostMapping("/{id}/cancel")
    public ResponseEntity<Void> cancel(
            Authentication authentication,

            @PathVariable Long id
    ) {

        Long userId =
                currentUser.id(
                        authentication
                );


        orderService.cancelOrder(
                userId,
                id
        );


        return ResponseEntity
                .noContent()
                .build();
    }
}