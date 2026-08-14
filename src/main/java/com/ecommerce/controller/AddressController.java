package com.ecommerce.controller;

import com.ecommerce.dto.request.AddressRequest;
import com.ecommerce.security.CurrentUser;
import com.ecommerce.service.AddressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;
    private final CurrentUser currentUser;

    @GetMapping
    public ResponseEntity<?> getAll(Authentication auth) {
        return ResponseEntity.ok(addressService.getUserAddresses(currentUser.id(auth)));
    }

    @PostMapping
    public ResponseEntity<?> add(Authentication auth, @Valid @RequestBody AddressRequest request) {
        return ResponseEntity.ok(addressService.addAddress(currentUser.id(auth), request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(Authentication auth, @PathVariable Long id,
                                    @Valid @RequestBody AddressRequest request) {
        return ResponseEntity.ok(addressService.updateAddress(currentUser.id(auth), id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(Authentication auth, @PathVariable Long id) {
        addressService.deleteAddress(currentUser.id(auth), id);
        return ResponseEntity.noContent().build();
    }
}