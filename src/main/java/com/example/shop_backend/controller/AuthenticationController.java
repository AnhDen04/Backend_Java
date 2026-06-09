package com.example.shop_backend.controller;

import com.example.shop_backend.dto.AuthResponse;
import com.example.shop_backend.dto.LoginRequest;
import com.example.shop_backend.dto.RegisterRequest;
import com.example.shop_backend.entity.User;
import com.example.shop_backend.service.AuthenticationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth") // Endpoint gốc cho các nghiệp vụ xác thực (Authentication)
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService service;
    // Endpoint xử lý yêu cầu đăng ký tài khoản mới vào hệ thống
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(service.register(request));
    }
    // Endpoint xử lý yêu cầu đăng nhập, kiểm tra thông tin và cấp phát JWT token
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(service.login(request));
    }
}