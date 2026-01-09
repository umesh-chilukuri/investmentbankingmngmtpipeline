package com.bank.investment_banking_backend.authservice;
import com.bank.investment_banking_backend.auth.AuthService;
import com.bank.investment_banking_backend.auth.dto.LoginRequest;
import com.bank.investment_banking_backend.auth.dto.LoginResponse;
import com.bank.investment_banking_backend.common.enums.Role;
import com.bank.investment_banking_backend.common.exception.ResourceNotFoundException;
import com.bank.investment_banking_backend.common.exception.UnauthorizedActionException;
import com.bank.investment_banking_backend.security.JwtTokenProvider;
import com.bank.investment_banking_backend.user.UserRepository;
import com.bank.investment_banking_backend.user.model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private AuthService authService;

    // ✅ 1. Successful login
    @Test
    void login_shouldReturnToken_whenCredentialsAreValid() {

        LoginRequest request = new LoginRequest();
        request.setUsername("admin");
        request.setPassword("admin123");

        User user = new User(
                "1",
                "admin",
                "admin@bank.com",
                "encodedPassword",
                Role.ADMIN,
                true,
                Instant.now()
        );

        when(userRepository.findByUsername("admin"))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("admin123", "encodedPassword"))
                .thenReturn(true);
        when(jwtTokenProvider.generateToken("admin", "ADMIN"))
                .thenReturn("fake-jwt");

        LoginResponse response = authService.login(request);

        assertEquals("fake-jwt", response.getToken());
        assertEquals("admin", response.getUsername());
        assertEquals("ADMIN", response.getRole());
    }


    @Test
    void login_shouldThrowException_whenUserNotFound() {

        LoginRequest request = new LoginRequest();
        request.setUsername("unknown");
        request.setPassword("pass");

        when(userRepository.findByUsername("unknown"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> authService.login(request));
    }


    @Test
    void login_shouldThrowException_whenUserIsInactive() {

        LoginRequest request = new LoginRequest();
        request.setUsername("user");
        request.setPassword("pass");

        User user = new User(
                "1",
                "user",
                "user@bank.com",
                "encoded",
                Role.USER,
                false, //
                Instant.now()
        );

        when(userRepository.findByUsername("user"))
                .thenReturn(Optional.of(user));

        assertThrows(UnauthorizedActionException.class,
                () -> authService.login(request));
    }

    //
    @Test
    void login_shouldThrowException_whenPasswordIsWrong() {

        LoginRequest request = new LoginRequest();
        request.setUsername("user");
        request.setPassword("wrong");

        User user = new User(
                "1",
                "user",
                "user@bank.com",
                "encoded",
                Role.USER,
                true,
                Instant.now()
        );

        when(userRepository.findByUsername("user"))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "encoded"))
                .thenReturn(false);

        assertThrows(UnauthorizedActionException.class,
                () -> authService.login(request));
    }
}