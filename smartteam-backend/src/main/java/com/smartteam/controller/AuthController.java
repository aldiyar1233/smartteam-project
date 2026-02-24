package com.smartteam.controller;

import com.smartteam.dto.request.ForgotPasswordRequest;
import com.smartteam.dto.request.LoginRequest;
import com.smartteam.dto.request.RegisterRequest;
import com.smartteam.dto.request.ResetPasswordRequest;
import com.smartteam.dto.response.AuthResponse;
import com.smartteam.service.AuthService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        log.info("Registration attempt for username: {}", request.getUsername());
        AuthResponse response = authService.register(request);
        log.info("User registered successfully: {}", request.getUsername());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        log.info("Login attempt for username: {}", request.getUsername());
        AuthResponse response = authService.login(request);
        log.info("User logged in successfully: {}", request.getUsername());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        log.info("Forgot password request for email: {}", request.getEmail());
        String token = authService.forgotPassword(request);
        return ResponseEntity.ok(Map.of(
                "message", "Password reset token generated successfully",
                "token", token // In production, send via email instead
        ));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        log.info("Reset password request received");
        String message = authService.resetPassword(request);
        return ResponseEntity.ok(Map.of("message", message));
    }
}