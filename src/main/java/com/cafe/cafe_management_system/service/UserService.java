package com.cafe.cafe_management_system.service;

import com.cafe.cafe_management_system.dto.RegisterRequest;
import com.cafe.cafe_management_system.entity.User;

public interface UserService {

    /**
     * Registers a new user after checking for duplicate username/email
     * and hashing the password. Defaults role to CUSTOMER if not provided.
     */
    User registerUser(RegisterRequest request);
}