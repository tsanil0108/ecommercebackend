package com.ecommerce.security;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
public class CurrentUser {
    public Long id(Authentication authentication) {
        return ((CustomUserDetails) authentication.getPrincipal()).getId();
    }
}