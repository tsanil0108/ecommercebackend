package com.ecommerce.service.impl;

import com.ecommerce.dto.response.DashboardResponse;
import com.ecommerce.dto.response.OrderResponse;
import com.ecommerce.entity.Inventory;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminDashboardServiceImpl implements AdminDashboardService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final InventoryRepository inventoryRepository;

    @Override
    public DashboardResponse getDashboard() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);

        long totalProducts = productRepository.count();
        long activeProducts = productRepository.countByStatus(ProductStatus.ACTIVE);

        long totalOrders = orderRepository.count();
        long todaysOrders = orderRepository.countByCreatedAtBetween(startOfDay, endOfDay);

        BigDecimal totalRevenue = orderRepository.calculateTotalRevenue();

        long lowStockCount = inventoryRepository.findByAvailableQuantityLessThanEqual(5).size();
        long outOfStockCount = inventoryRepository.findByAvailableQuantity(0).size();

        List<OrderResponse> recentOrders = orderRepository
                .findRecentOrders(PageRequest.of(0, 10))
                .map(OrderMapper::toResponse)
                .getContent();

        return DashboardResponse.builder()
                .totalProducts(totalProducts)
                .activeProducts(activeProducts)
                .totalOrders(totalOrders)
                .todaysOrders(todaysOrders)
                .pendingOrders(orderRepository.countByStatus(OrderStatus.PLACED))
                .confirmedOrders(orderRepository.countByStatus(OrderStatus.CONFIRMED))
                .shippedOrders(orderRepository.countByStatus(OrderStatus.SHIPPED))
                .deliveredOrders(orderRepository.countByStatus(OrderStatus.DELIVERED))
                .totalRevenue(totalRevenue)
                .lowStockCount(lowStockCount)
                .outOfStockCount(outOfStockCount)
                .recentOrders(recentOrders)
                .topSellingProducts(Collections.emptyList()) // add aggregation query when order volume is tracked
                .build();
    }
}