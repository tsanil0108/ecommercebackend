package com.ecommerce.controller;

import com.ecommerce.dto.request.ReturnRequest;
import com.ecommerce.enums.ReturnStatus;
import com.ecommerce.security.CurrentUser;
import com.ecommerce.service.ReturnService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class ReturnController {

    private final ReturnService returnService;
    private final CurrentUser currentUser;

    @PostMapping("/api/returns")
    public ResponseEntity<?> request(Authentication auth, @Valid @RequestBody ReturnRequest request) {
        return ResponseEntity.ok(returnService.requestReturn(currentUser.id(auth), request));
    }

    @PatchMapping("/api/admin/returns/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestParam ReturnStatus status) {
        return ResponseEntity.ok(returnService.updateReturnStatus(id, status));
    }
}