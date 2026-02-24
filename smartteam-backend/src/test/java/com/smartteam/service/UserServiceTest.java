package com.smartteam.service;

import com.smartteam.dto.request.ChangePasswordRequest;
import com.smartteam.dto.request.UpdateProfileRequest;
import com.smartteam.dto.response.UserResponse;
import com.smartteam.entity.User;
import com.smartteam.exception.CustomExceptions;
import com.smartteam.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(10L);
        user.setName("Test User");
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setPassword("encodedPassword");
        user.setRole(User.Role.MEMBER);
        user.setIsActive(true);
    }

    @Test
    void getUserById_success() {
        when(userRepository.findById(10L)).thenReturn(Optional.of(user));

        UserResponse resp = userService.getUserById(10L);

        assertNotNull(resp);
        assertEquals(10L, resp.getId());
        assertEquals("testuser", resp.getUsername());
        verify(userRepository).findById(10L);
    }

    @Test
    void getUserByUsername_success() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));

        UserResponse resp = userService.getUserByUsername("testuser");

        assertNotNull(resp);
        assertEquals("testuser", resp.getUsername());
        verify(userRepository).findByUsername("testuser");
    }

    @Test
    void getAllUsers_success() {
        when(userRepository.findAll()).thenReturn(List.of(user));

        List<UserResponse> list = userService.getAllUsers();

        assertEquals(1, list.size());
        assertEquals("testuser", list.get(0).getUsername());
        verify(userRepository).findAll();
    }

    @Test
    void getActiveUsers_success() {
        when(userRepository.findByIsActive(true)).thenReturn(List.of(user));

        List<UserResponse> list = userService.getActiveUsers();

        assertEquals(1, list.size());
        assertTrue(list.get(0).getIsActive());
        verify(userRepository).findByIsActive(true);
    }

    @Test
    void updateProfile_success() {
        UpdateProfileRequest req = new UpdateProfileRequest();
        req.setName("New Name");
        req.setEmail("new@example.com");

        when(userRepository.findById(10L)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserResponse resp = userService.updateProfile(10L, req);

        assertNotNull(resp);
        assertEquals("New Name", resp.getName());
        assertEquals("new@example.com", resp.getEmail());

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();
        assertEquals("New Name", saved.getName());
        assertEquals("new@example.com", saved.getEmail());
    }

    @Test
    void updateProfile_throwsDuplicateResource_whenEmailAlreadyExists() {
        UpdateProfileRequest req = new UpdateProfileRequest();
        req.setName("New Name");
        req.setEmail("existing@example.com");

        when(userRepository.findById(10L)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

        assertThrows(CustomExceptions.DuplicateResourceException.class, () -> userService.updateProfile(10L, req));
        verify(userRepository, never()).save(any());
    }

    @Test
    void changePassword_success() {
        ChangePasswordRequest req = new ChangePasswordRequest();
        req.setCurrentPassword("oldPass");
        req.setNewPassword("newPass");

        when(userRepository.findById(10L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("oldPass", "encodedPassword")).thenReturn(true);
        when(passwordEncoder.encode("newPass")).thenReturn("newEncoded");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        String msg = userService.changePassword(10L, req);

        assertEquals("Password changed successfully", msg);
        verify(passwordEncoder).encode("newPass");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void changePassword_throwsBadRequest_whenCurrentPasswordIncorrect() {
        ChangePasswordRequest req = new ChangePasswordRequest();
        req.setCurrentPassword("wrong");
        req.setNewPassword("newPass");

        when(userRepository.findById(10L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "encodedPassword")).thenReturn(false);

        assertThrows(CustomExceptions.BadRequestException.class, () -> userService.changePassword(10L, req));
        verify(userRepository, never()).save(any());
    }
}
