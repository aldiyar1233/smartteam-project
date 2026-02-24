package com.smartteam.service;

import com.smartteam.dto.request.ForgotPasswordRequest;
import com.smartteam.dto.request.LoginRequest;
import com.smartteam.dto.request.RegisterRequest;
import com.smartteam.dto.request.ResetPasswordRequest;
import com.smartteam.dto.response.AuthResponse;
import com.smartteam.entity.PasswordResetToken;
import com.smartteam.entity.User;
import com.smartteam.exception.CustomExceptions;
import com.smartteam.repository.PasswordResetTokenRepository;
import com.smartteam.repository.UserRepository;
import com.smartteam.security.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private PasswordResetTokenRepository passwordResetTokenRepository;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        log.debug("Processing registration for username: {}", request.getUsername());

        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("Registration failed: Email already exists - {}", request.getEmail());
            throw new CustomExceptions.DuplicateResourceException("Email already exists");
        }

        if (userRepository.existsByUsername(request.getUsername())) {
            log.warn("Registration failed: Username already exists - {}", request.getUsername());
            throw new CustomExceptions.DuplicateResourceException("Username already exists");
        }

        User user = new User();
        user.setName(request.getName());
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        long userCount = userRepository.count();
        if (userCount == 0) {
            user.setRole(User.Role.ADMIN);
            log.info("First user registered as ADMIN: {}", request.getUsername());
        } else {
            user.setRole(User.Role.MEMBER);
        }

        user.setIsActive(true);

        User savedUser = userRepository.save(user);
        log.info("User registered successfully: {} with role {}", savedUser.getUsername(), savedUser.getRole());

        String token = jwtUtil.generateToken(
                savedUser.getUsername(),
                savedUser.getId(),
                savedUser.getRole().name()
        );

        return AuthResponse.builder()
                .token(token)
                .id(savedUser.getId())
                .username(savedUser.getUsername())
                .name(savedUser.getName())
                .email(savedUser.getEmail())
                .role(savedUser.getRole().name())
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        log.debug("Processing login for username: {}", request.getUsername());

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new CustomExceptions.ResourceNotFoundException("User not found"));

        if (!user.getIsActive()) {
            log.warn("Login failed: Account deactivated - {}", request.getUsername());
            throw new CustomExceptions.UnauthorizedException("Account is deactivated");
        }

        String token = jwtUtil.generateToken(
                user.getUsername(),
                user.getId(),
                user.getRole().name()
        );

        log.info("User logged in successfully: {}", user.getUsername());

        return AuthResponse.builder()
                .token(token)
                .id(user.getId())
                .username(user.getUsername())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }

    @Transactional
    public String forgotPassword(ForgotPasswordRequest request) {
        log.info("Password reset requested for email: {}", request.getEmail());

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new CustomExceptions.ResourceNotFoundException("User with this email not found"));

        // Delete any existing tokens for this user
        passwordResetTokenRepository.deleteByUser(user);

        // Generate a unique token
        String token = UUID.randomUUID().toString();

        // Create and save the reset token (valid for 1 hour)
        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setToken(token);
        resetToken.setUser(user);
        resetToken.setExpiryDate(LocalDateTime.now().plusHours(1));
        resetToken.setUsed(false);
        passwordResetTokenRepository.save(resetToken);

        log.info("Password reset token generated for user: {}", user.getUsername());

        // For demo purposes, return the token
        // In production, send this via email
        return token;
    }

    @Transactional
    public String resetPassword(ResetPasswordRequest request) {
        log.info("Processing password reset with token");

        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(request.getToken())
                .orElseThrow(() -> new CustomExceptions.BadRequestException("Invalid reset token"));

        if (resetToken.getUsed()) {
            log.warn("Password reset failed: Token already used");
            throw new CustomExceptions.BadRequestException("Reset token has already been used");
        }

        if (resetToken.isExpired()) {
            log.warn("Password reset failed: Token expired");
            throw new CustomExceptions.BadRequestException("Reset token has expired");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        resetToken.setUsed(true);
        passwordResetTokenRepository.save(resetToken);

        log.info("Password reset successfully for user: {}", user.getUsername());

        return "Password has been reset successfully";
    }
}