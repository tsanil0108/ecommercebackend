package com.ecommerce.service;

import com.ecommerce.dto.response.UserResponse;

public interface UserService {
    UserResponse getCurrentUser(Long userId);
    UserResponse updateProfile(Long userId, String name, String phone);
}