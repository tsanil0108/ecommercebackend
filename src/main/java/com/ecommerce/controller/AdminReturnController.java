package com.ecommerce.controller;

import com.ecommerce.dto.response.ReturnResponse;
import com.ecommerce.enums.ReturnStatus;
import com.ecommerce.service.ReturnService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/admin/returns")
@RequiredArgsConstructor
public class AdminReturnController {

    private final ReturnService returnService;


    // =====================================================
    // ADMIN - GET ALL RETURNS
    //
    // GET:
    // /api/admin/returns
    //
    // Optional:
    // ?status=REQUESTED
    // ?page=0
    // ?size=20
    // ?sort=createdAt,desc
    // =====================================================

    @GetMapping
    public ResponseEntity<Page<ReturnResponse>> getAllReturns(
            @RequestParam(required = false)
            ReturnStatus status,

            Pageable pageable
    ) {

        Page<ReturnResponse> response =
                returnService.getAllReturns(
                        status,
                        pageable
                );


        return ResponseEntity.ok(
                response
        );
    }


    // =====================================================
    // ADMIN - RETURN DETAIL
    //
    // GET:
    // /api/admin/returns/{id}
    // =====================================================

    @GetMapping("/{id}")
    public ResponseEntity<ReturnResponse> getReturnDetail(
            @PathVariable Long id
    ) {

        ReturnResponse response =
                returnService.getReturnForAdmin(
                        id
                );


        return ResponseEntity.ok(
                response
        );
    }


    // =====================================================
    // ADMIN - UPDATE RETURN STATUS
    //
    // PATCH:
    // /api/admin/returns/{id}/status?status=APPROVED
    //
    // FLOW:
    //
    // REQUESTED
    //    ↓
    // APPROVED / REJECTED
    //
    // APPROVED
    //    ↓
    // PICKUP_SCHEDULED
    //
    // PICKUP_SCHEDULED
    //    ↓
    // PICKED_UP
    //
    // PICKED_UP
    //    ↓
    // RECEIVED
    //
    // RECEIVED
    //    ↓
    // REFUND_PROCESSING
    //
    // REFUND_PROCESSING
    //    ↓
    // REFUNDED
    // =====================================================

    @PatchMapping("/{id}/status")
    public ResponseEntity<ReturnResponse> updateReturnStatus(
            @PathVariable Long id,

            @RequestParam
            ReturnStatus status
    ) {

        ReturnResponse response =
                returnService.updateReturnStatus(
                        id,
                        status
                );


        return ResponseEntity.ok(
                response
        );
    }
}