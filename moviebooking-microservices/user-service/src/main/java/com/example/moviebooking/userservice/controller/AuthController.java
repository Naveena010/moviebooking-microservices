package com.example.moviebooking.userservice.controller;

import com.example.moviebooking.userservice.dto.AuthResponse;
import com.example.moviebooking.userservice.dto.LoginRequest;
import com.example.moviebooking.userservice.dto.RegisterRequest;
import com.example.moviebooking.userservice.dto.RegisterResponse;
import com.example.moviebooking.userservice.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public RegisterResponse register(@RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
