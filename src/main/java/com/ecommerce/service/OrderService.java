package com.ecommerce.service;

import com.ecommerce.dto.request.CreateOrderRequest;
import com.ecommerce.dto.request.OrderStatusRequest;
import com.ecommerce.dto.response.OrderDetailResponse;
import com.ecommerce.dto.response.OrderResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderService {
    OrderDetailResponse createOrder(Long userId, CreateOrderRequest request);
    OrderDetailResponse getOrder(Long userId, Long orderId);
    OrderDetailResponse getOrderForAdmin(Long orderId);
    Page<OrderResponse> getUserOrders(Long userId, Pageable pageable);
    Page<OrderResponse> getAllOrders(Pageable pageable);
    OrderDetailResponse updateOrderStatus(Long orderId, OrderStatusRequest request);
    void cancelOrder(Long userId, Long orderId);
}