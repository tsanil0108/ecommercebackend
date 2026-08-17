package com.ecommerce.controller;

import com.ecommerce.enums.ProductStatus;

import com.ecommerce.service.FileStorageService;
import com.ecommerce.service.ProductService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Pageable;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/v1/adminproduct")
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductService productService;

    private final FileStorageService fileStorageService;


    // =====================================================
    // LIST PRODUCTS
    // =====================================================

    @GetMapping
    public ResponseEntity<?> list(
            @RequestParam(required = false)
            String keyword,

            @RequestParam(required = false)
            Long categoryId,

            @RequestParam(required = false)
            ProductStatus status,

            Pageable pageable
    ) {

        return ResponseEntity.ok(
                productService.adminSearchProducts(
                        keyword,
                        categoryId,
                        status,
                        pageable
                )
        );
    }


    // =====================================================
    // GET PRODUCT
    // =====================================================

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(
            @PathVariable
            Long id
    ) {

        return ResponseEntity.ok(
                productService.getProductById(
                        id
                )
        );
    }


    // =====================================================
    // UPLOAD IMAGES
    // =====================================================

    @PostMapping(
            value = "/images",
            consumes = "multipart/form-data"
    )
    public ResponseEntity<?> uploadImages(
            @RequestParam("files")
            List<MultipartFile> files
    ) {

        List<String> urls =
                fileStorageService
                        .storeAll(
                                files
                        );


        return ResponseEntity.ok(
                Map.of(
                        "urls",
                        urls
                )
        );
    }
}