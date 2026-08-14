package com.ecommerce.controller;

import com.ecommerce.security.CurrentUser;
import com.ecommerce.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final CurrentUser currentUser;

    @GetMapping("/me")
    public ResponseEntity<?> getMe(Authentication auth) {
        return ResponseEntity.ok(userService.getCurrentUser(currentUser.id(auth)));
    }

    @PutMapping("/me")
    public ResponseEntity<?> updateMe(Authentication auth,
                                      @RequestParam(required = false) String name,
                                      @RequestParam(required = false) String phone) {
        return ResponseEntity.ok(userService.updateProfile(currentUser.id(auth), name, phone));
    }
}