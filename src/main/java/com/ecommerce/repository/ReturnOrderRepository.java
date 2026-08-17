package com.ecommerce.repository;

import com.ecommerce.entity.ReturnOrder;
import com.ecommerce.enums.ReturnStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReturnOrderRepository
        extends JpaRepository<ReturnOrder, Long> {


    List<ReturnOrder> findByUserId(
            Long userId
    );


    Page<ReturnOrder>
    findByUserIdOrderByCreatedAtDesc(
            Long userId,
            Pageable pageable
    );


    Optional<ReturnOrder>
    findByIdAndUserId(
            Long id,
            Long userId
    );


    Page<ReturnOrder>
    findByStatus(
            ReturnStatus status,
            Pageable pageable
    );


    List<ReturnOrder>
    findByOrderId(
            Long orderId
    );


    Page<ReturnOrder>
    findAllByOrderByCreatedAtDesc(
            Pageable pageable
    );
}