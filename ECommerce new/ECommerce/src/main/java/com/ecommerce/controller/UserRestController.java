package com.ecommerce.controller;

import com.ecommerce.dto.UserResponse;
import com.ecommerce.service.interfaces.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserRestController {

    private final AuthService authService;

    @GetMapping("/me")
    public UserResponse me() {
        return authService.getCurrentUser();
    }
}
