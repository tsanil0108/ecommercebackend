package com.ecommerce.service;

import com.ecommerce.dto.request.ReturnRequest;
import com.ecommerce.dto.response.ReturnResponse;

import com.ecommerce.enums.ReturnStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ReturnService {

    // CUSTOMER

    ReturnResponse requestReturn(
            Long userId,
            ReturnRequest request
    );


    Page<ReturnResponse> getMyReturns(
            Long userId,
            Pageable pageable
    );


    ReturnResponse getMyReturn(
            Long userId,
            Long returnId
    );


    // ADMIN

    Page<ReturnResponse> getAllReturns(
            ReturnStatus status,
            Pageable pageable
    );


    ReturnResponse getReturnForAdmin(
            Long returnId
    );


    ReturnResponse updateReturnStatus(
            Long returnId,
            ReturnStatus status
    );
}