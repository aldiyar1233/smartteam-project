package com.smartteam.service;

import com.smartteam.dto.request.LoginRequest;
import com.smartteam.dto.request.RegisterRequest;
import com.smartteam.dto.response.AuthResponse;
import com.smartteam.entity.User;
import com.smartteam.exception.CustomExceptions;
import com.smartteam.repository.UserRepository;
import com.smartteam.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit-тесты для AuthService
 * Проверяют функциональность регистрации и входа пользователей
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Тесты сервиса авторизации")
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private User testUser;

    @BeforeEach
    void setUp() {
        // Подготовка тестовых данных
        registerRequest = new RegisterRequest();
        registerRequest.setName("Test User");
        registerRequest.setUsername("testuser");
        registerRequest.setEmail("test@example.com");
        registerRequest.setPassword("password123");

        loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");

        testUser = new User();
        testUser.setId(1L);
        testUser.setName("Test User");
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setPassword("encodedPassword");
        testUser.setRole(User.Role.MEMBER);
        testUser.setIsActive(true);
    }

    @Test
    @DisplayName("Успешная регистрация нового пользователя")
    void testRegisterSuccess() {
        // Arrange
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.count()).thenReturn(1L);
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(jwtUtil.generateToken(anyString(), anyLong(), anyString())).thenReturn("test-token");

        // Act
        AuthResponse response = authService.register(registerRequest);

        // Assert
        assertNotNull(response, "Response не должен быть null");
        assertEquals("testuser", response.getUsername(), "Username должен совпадать");
        assertEquals("test-token", response.getToken(), "Token должен присутствовать");
        assertEquals("Test User", response.getName(), "Имя должно совпадать");
        
        // Проверяем, что методы были вызваны
        verify(userRepository, times(1)).save(any(User.class));
        verify(passwordEncoder, times(1)).encode("password123");
        verify(jwtUtil, times(1)).generateToken(anyString(), anyLong(), anyString());
    }

    @Test
    @DisplayName("Регистрация с дубликатом email - ошибка")
    void testRegisterDuplicateEmail() {
        // Arrange
        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        // Act & Assert
        CustomExceptions.DuplicateResourceException exception = assertThrows(
            CustomExceptions.DuplicateResourceException.class,
            () -> authService.register(registerRequest),
            "Должно выбросить DuplicateResourceException"
        );
        
        assertEquals("Email already exists", exception.getMessage());
        
        // Проверяем, что save не был вызван
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Регистрация с дубликатом username - ошибка")
    void testRegisterDuplicateUsername() {
        // Arrange
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByUsername(anyString())).thenReturn(true);

        // Act & Assert
        CustomExceptions.DuplicateResourceException exception = assertThrows(
            CustomExceptions.DuplicateResourceException.class,
            () -> authService.register(registerRequest),
            "Должно выбросить DuplicateResourceException"
        );
        
        assertEquals("Username already exists", exception.getMessage());
    }

    @Test
    @DisplayName("Первый пользователь становится админом")
    void testFirstUserBecomesAdmin() {
        // Arrange
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.count()).thenReturn(0L); // Первый пользователь
        
        User adminUser = new User();
        adminUser.setId(1L);
        adminUser.setRole(User.Role.ADMIN);
        adminUser.setUsername("firstuser");
        
        when(userRepository.save(any(User.class))).thenReturn(adminUser);
        when(jwtUtil.generateToken(anyString(), anyLong(), anyString())).thenReturn("admin-token");

        // Act
        AuthResponse response = authService.register(registerRequest);

        // Assert
        assertNotNull(response);
        verify(userRepository, times(1)).count();
    }

    @Test
    @DisplayName("Успешный вход в систему")
    void testLoginSuccess() {
        // Arrange
        Authentication authentication = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(testUser));
        when(jwtUtil.generateToken(anyString(), anyLong(), anyString())).thenReturn("login-token");

        // Act
        AuthResponse response = authService.login(loginRequest);

        // Assert
        assertNotNull(response, "Response не должен быть null");
        assertEquals("testuser", response.getUsername());
        assertEquals("login-token", response.getToken());
        assertEquals("MEMBER", response.getRole());
        
        verify(authenticationManager, times(1)).authenticate(any());
        verify(jwtUtil, times(1)).generateToken("testuser", 1L, "MEMBER");
    }

    @Test
    @DisplayName("Вход неактивного пользователя - ошибка")
    void testLoginInactiveUser() {
        // Arrange
        testUser.setIsActive(false);
        Authentication authentication = mock(Authentication.class);
        
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(testUser));

        // Act & Assert
        CustomExceptions.UnauthorizedException exception = assertThrows(
            CustomExceptions.UnauthorizedException.class,
            () -> authService.login(loginRequest),
            "Должно выбросить UnauthorizedException для неактивного пользователя"
        );
        
        assertEquals("Account is deactivated", exception.getMessage());
        
        // Token не должен быть сгенерирован
        verify(jwtUtil, never()).generateToken(anyString(), anyLong(), anyString());
    }

    @Test
    @DisplayName("Вход с несуществующим пользователем - ошибка")
    void testLoginUserNotFound() {
        // Arrange
        Authentication authentication = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
            CustomExceptions.ResourceNotFoundException.class,
            () -> authService.login(loginRequest),
            "Должно выбросить ResourceNotFoundException"
        );
    }
}