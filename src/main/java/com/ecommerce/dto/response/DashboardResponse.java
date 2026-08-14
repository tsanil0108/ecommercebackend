package com.ecommerce.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DashboardResponse {
    private long totalProducts;
    private long activeProducts;
    private long totalOrders;
    private long todaysOrders;
    private long pendingOrders;
    private long confirmedOrders;
    private long shippedOrders;
    private long deliveredOrders;
    private BigDecimal totalRevenue;
    private long lowStockCount;
    private long outOfStockCount;
    private List<OrderResponse> recentOrders;
    private List<ProductResponse> topSellingProducts;
}