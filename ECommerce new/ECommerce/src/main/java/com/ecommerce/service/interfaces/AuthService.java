package com.ecommerce.service.interfaces;

import com.ecommerce.dto.*;

public interface AuthService {

    UserResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    UserResponse getCurrentUser();

    MessageResponse logout();
}
