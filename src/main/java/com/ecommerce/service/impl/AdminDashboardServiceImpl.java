package com.ecommerce.service.impl;

import com.ecommerce.dto.response.DashboardResponse;
import com.ecommerce.dto.response.OrderResponse;

import com.ecommerce.enums.OrderStatus;
import com.ecommerce.enums.ProductStatus;

import com.ecommerce.mapper.OrderMapper;

import com.ecommerce.repository.InventoryRepository;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.ProductRepository;

import com.ecommerce.service.AdminDashboardService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.PageRequest;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import java.time.LocalDate;
import java.time.LocalDateTime;

import java.util.Collections;
import java.util.List;


@Service
@RequiredArgsConstructor
public class AdminDashboardServiceImpl
        implements AdminDashboardService {

    private final ProductRepository productRepository;

    private final OrderRepository orderRepository;

    private final InventoryRepository inventoryRepository;


    @Override
    @Transactional(readOnly = true)
    public DashboardResponse getDashboard() {

        // =================================================
        // TODAY RANGE
        // =================================================

        LocalDateTime startOfDay =
                LocalDate
                        .now()
                        .atStartOfDay();


        LocalDateTime endOfDay =
                startOfDay.plusDays(1);


        // =================================================
        // PRODUCTS
        // =================================================

        long totalProducts =
                productRepository.count();


        long activeProducts =
                productRepository
                        .countByStatus(
                                ProductStatus.ACTIVE
                        );


        // =================================================
        // ORDERS
        // =================================================

        long totalOrders =
                orderRepository.count();


        long todaysOrders =
                orderRepository
                        .countByCreatedAtBetween(
                                startOfDay,
                                endOfDay
                        );


        long pendingOrders =
                orderRepository
                        .countByStatus(
                                OrderStatus.PLACED
                        );


        long confirmedOrders =
                orderRepository
                        .countByStatus(
                                OrderStatus.CONFIRMED
                        );


        long shippedOrders =
                orderRepository
                        .countByStatus(
                                OrderStatus.SHIPPED
                        );


        long deliveredOrders =
                orderRepository
                        .countByStatus(
                                OrderStatus.DELIVERED
                        );


        // =================================================
        // REVENUE
        // =================================================

        BigDecimal totalRevenue =
                orderRepository
                        .calculateTotalRevenue();


        if (totalRevenue == null) {
            totalRevenue =
                    BigDecimal.ZERO;
        }


        // =================================================
        // INVENTORY
        // =================================================

        long lowStockCount =
                inventoryRepository
                        .findByAvailableQuantityLessThanEqual(
                                5
                        )
                        .size();


        long outOfStockCount =
                inventoryRepository
                        .findByAvailableQuantity(
                                0
                        )
                        .size();


        // =================================================
        // RECENT ORDERS
        // =================================================

        List<OrderResponse> recentOrders =
                orderRepository
                        .findRecentOrders(
                                PageRequest.of(
                                        0,
                                        10
                                )
                        )
                        .map(
                                OrderMapper::toResponse
                        )
                        .getContent();


        // =================================================
        // RESPONSE
        // =================================================

        return DashboardResponse
                .builder()

                .totalProducts(
                        totalProducts
                )

                .activeProducts(
                        activeProducts
                )

                .totalOrders(
                        totalOrders
                )

                .todaysOrders(
                        todaysOrders
                )

                .pendingOrders(
                        pendingOrders
                )

                .confirmedOrders(
                        confirmedOrders
                )

                .shippedOrders(
                        shippedOrders
                )

                .deliveredOrders(
                        deliveredOrders
                )

                .totalRevenue(
                        totalRevenue
                )

                .lowStockCount(
                        lowStockCount
                )

                .outOfStockCount(
                        outOfStockCount
                )

                .recentOrders(
                        recentOrders
                )

                .topSellingProducts(
                        Collections.emptyList()
                )

                .build();
    }
}