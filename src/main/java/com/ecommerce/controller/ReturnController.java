package com.ecommerce.controller;

import com.ecommerce.dto.request.ReturnRequest;
import com.ecommerce.dto.response.ReturnResponse;
import com.ecommerce.security.CurrentUser;
import com.ecommerce.service.ReturnService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/returns")
@RequiredArgsConstructor
public class ReturnController {

    private final ReturnService returnService;

    private final CurrentUser currentUser;


    // =====================================================
    // CUSTOMER - CREATE RETURN REQUEST
    //
    // POST /api/returns
    // =====================================================

    @PostMapping
    public ResponseEntity<ReturnResponse> requestReturn(
            Authentication authentication,

            @Valid
            @RequestBody
            ReturnRequest request
    ) {

        Long userId =
                currentUser.id(
                        authentication
                );


        ReturnResponse response =
                returnService.requestReturn(
                        userId,
                        request
                );


        return ResponseEntity.ok(
                response
        );
    }


    // =====================================================
    // CUSTOMER - MY RETURNS
    //
    // GET /api/returns
    // =====================================================

    @GetMapping
    public ResponseEntity<Page<ReturnResponse>> getMyReturns(
            Authentication authentication,

            Pageable pageable
    ) {

        Long userId =
                currentUser.id(
                        authentication
                );


        Page<ReturnResponse> response =
                returnService.getMyReturns(
                        userId,
                        pageable
                );


        return ResponseEntity.ok(
                response
        );
    }


    // =====================================================
    // CUSTOMER - RETURN DETAIL
    //
    // GET /api/returns/{id}
    // =====================================================

    @GetMapping("/{id}")
    public ResponseEntity<ReturnResponse> getMyReturnDetail(
            Authentication authentication,

            @PathVariable Long id
    ) {

        Long userId =
                currentUser.id(
                        authentication
                );


        ReturnResponse response =
                returnService.getMyReturn(
                        userId,
                        id
                );


        return ResponseEntity.ok(
                response
        );
    }
}