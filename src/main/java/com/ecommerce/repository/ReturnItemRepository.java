package com.ecommerce.repository;

import com.ecommerce.entity.ReturnItem;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReturnItemRepository
        extends JpaRepository<ReturnItem, Long> {


    List<ReturnItem>
    findByReturnOrderId(
            Long returnOrderId
    );


    List<ReturnItem>
    findByOrderItemId(
            Long orderItemId
    );
}