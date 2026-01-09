package com.bank.investment_banking_backend.user.service;


import com.bank.investment_banking_backend.common.enums.Role;
import com.bank.investment_banking_backend.user.UserRepository;
import com.bank.investment_banking_backend.user.UserService;
import com.bank.investment_banking_backend.user.dto.CreateAdminUserRequest;
import com.bank.investment_banking_backend.user.dto.CreateUserRequest;
import com.bank.investment_banking_backend.user.dto.UserResponse;
import com.bank.investment_banking_backend.user.model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    // ---------------- CREATE ADMIN ----------------

    @Test
    void createAdmin_shouldCreateAdminSuccessfully() {

        CreateAdminUserRequest request = new CreateAdminUserRequest();
        request.setUsername("admin1");
        request.setEmail("admin1@bank.com");
        request.setPassword("admin123");

        when(userRepository.existsByUsername("admin1")).thenReturn(false);
        when(userRepository.existsByEmail("admin1@bank.com")).thenReturn(false);
        when(passwordEncoder.encode("admin123")).thenReturn("encodedPwd");

        User savedUser = new User(
                "1",
                "admin1",
                "admin1@bank.com",
                "encodedPwd",
                Role.ADMIN,
                true,
                Instant.now()
        );

        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        UserResponse response = userService.createAdmin(request);

        assertNotNull(response);
        assertEquals("admin1", response.getUsername());
        assertEquals("ADMIN", response.getRole());
        assertTrue(response.isActive());
    }

    // ---------------- CREATE USER ----------------

    @Test
    void createUser_shouldCreateNormalUser() {

        CreateUserRequest request = new CreateUserRequest();
        request.setUsername("john");
        request.setEmail("john@bank.com");
        request.setPassword("john123");
        request.setRole("USER");

        when(userRepository.existsByUsername("john")).thenReturn(false);
        when(userRepository.existsByEmail("john@bank.com")).thenReturn(false);
        when(passwordEncoder.encode("john123")).thenReturn("encodedPwd");

        User savedUser = new User(
                "2",
                "john",
                "john@bank.com",
                "encodedPwd",
                Role.USER,
                true,
                Instant.now()
        );

        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        UserResponse response = userService.createUser(request);

        assertEquals("USER", response.getRole());
        assertEquals("john", response.getUsername());
    }

    // ---------------- UPDATE STATUS ----------------

    @Test
    void updateUserStatus_shouldDeactivateUser() {

        User user = new User(
                "3",
                "kiran",
                "kiran@bank.com",
                "pwd",
                Role.USER,
                true,
                Instant.now()
        );

        when(userRepository.findById("3"))
                .thenReturn(Optional.of(user));

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response =
                userService.updateUserStatus("3", false);

        assertFalse(response.isActive());
    }

    @Test
    void getAllUsers_shouldReturnUserResponses() {

        // Arrange
        User user1 = new User();
        user1.setId("1");
        user1.setUsername("john");
        user1.setEmail("john@bank.com");
        user1.setRole(Role.USER);
        user1.setActive(true);

        User user2 = new User();
        user2.setId("2");
        user2.setUsername("admin");
        user2.setEmail("admin@bank.com");
        user2.setRole(Role.ADMIN);
        user2.setActive(true);

        when(userRepository.findAll())
                .thenReturn(List.of(user1, user2));

        // Act
        List<UserResponse> responses = userService.getAllUsers();

        // Assert
        assertNotNull(responses);
        assertEquals(2, responses.size());

        assertEquals("john", responses.get(0).getUsername());
        assertEquals("USER", responses.get(0).getRole());

        assertEquals("admin", responses.get(1).getUsername());
        assertEquals("ADMIN", responses.get(1).getRole());
    }

    @Test
    void getAllUsers_shouldReturnEmptyList_whenNoUsersFound() {

        // Arrange
        when(userRepository.findAll())
                .thenReturn(List.of());

        // Act
        List<UserResponse> responses = userService.getAllUsers();

        // Assert
        assertNotNull(responses);
        assertTrue(responses.isEmpty());
    }

    @Test
    void getUserByUsername_shouldReturnUserResponse() {

        // Arrange
        User user = new User();
        user.setId("1");
        user.setUsername("john");
        user.setEmail("john@bank.com");
        user.setRole(Role.USER);
        user.setActive(true);

        when(userRepository.findByUsername("john"))
                .thenReturn(Optional.of(user));

        // Act
        UserResponse response = userService.getUserByUsername("john");

        // Assert
        assertNotNull(response);
        assertEquals("john", response.getUsername());
        assertEquals("john@bank.com", response.getEmail());
        assertEquals("USER", response.getRole());
        assertTrue(response.isActive());
    }


}
