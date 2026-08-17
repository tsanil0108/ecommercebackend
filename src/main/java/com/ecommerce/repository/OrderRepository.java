package com.ecommerce.repository;

import com.ecommerce.entity.Order;

import com.ecommerce.enums.OrderStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;

import java.time.LocalDateTime;

import java.util.Optional;


public interface OrderRepository
        extends JpaRepository<Order, Long> {


    Optional<Order> findByOrderNumber(
            String orderNumber
    );


    Optional<Order> findByIdAndUserId(
            Long id,
            Long userId
    );


    Page<Order> findByUserId(
            Long userId,
            Pageable pageable
    );


    Page<Order> findByStatus(
            OrderStatus status,
            Pageable pageable
    );


    long countByStatus(
            OrderStatus status
    );


    long countByCreatedAtBetween(
            LocalDateTime start,
            LocalDateTime end
    );


    long countByUserId(
            Long userId
    );


    long countByUserIdAndStatus(
            Long userId,
            OrderStatus status
    );


    @Query("""
        SELECT COALESCE(
            SUM(o.grandTotal),
            0
        )
        FROM Order o
        WHERE o.status <>
        com.ecommerce.enums.OrderStatus.CANCELLED
    """)
    BigDecimal calculateTotalRevenue();


    @Query("""
        SELECT o
        FROM Order o
        ORDER BY o.createdAt DESC
    """)
    Page<Order> findRecentOrders(
            Pageable pageable
    );
}