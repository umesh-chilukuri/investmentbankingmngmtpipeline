package com.bank.investment_banking_backend.exception;


import com.bank.investment_banking_backend.auth.AuthService;
import com.bank.investment_banking_backend.common.enums.Role;
import com.bank.investment_banking_backend.common.exception.ResourceAlreadyExistsException;
import com.bank.investment_banking_backend.common.exception.UnauthorizedActionException;
import com.bank.investment_banking_backend.user.UserService;
import com.bank.investment_banking_backend.user.model.User;
import org.junit.jupiter.api.Test;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;


import java.time.Instant;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private UserService userService;

    @Test
    void handleValidationError_shouldReturn400() throws Exception {

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }


    @Test
    void malformedJson_shouldReturn400() throws Exception {

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid request body"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void typeMismatch_shouldReturn400() throws Exception {

        mockMvc.perform(patch("/api/deals/1/value")
                        .param("value", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid parameter type"));
    }

    @Test
    void resourceNotFound_shouldReturn404() throws Exception {

        mockMvc.perform(get("/api/deals/unknown-id"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Deal not found"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void resourceAlreadyExists_shouldReturn409() throws Exception {

        when(userService.createUser(any()))
                .thenThrow(new ResourceAlreadyExistsException("Username already exists"));

        mockMvc.perform(post("/api/admin/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                          "username": "admin",
                          "email": "admin@bank.com",
                          "password": "pass",
                          "role": "USER"
                        }
                    """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Username already exists"));
    }

    @Test
    void unauthorizedAction_shouldReturn403() throws Exception {

        when(authService.login(any()))
                .thenThrow(new UnauthorizedActionException("User account is inactive"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "username": "user",
                              "password": "pass"
                            }
                        """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message")
                        .value("User account is inactive"));
    }

    @Test
    void noResourceFound_shouldReturn404() throws Exception {

        mockMvc.perform(get("/api/does-not-exist"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }



}
