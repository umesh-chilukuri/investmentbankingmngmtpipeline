package com.bank.investment_banking_backend.user;

import com.bank.investment_banking_backend.common.response.ApiResponse;
import com.bank.investment_banking_backend.user.dto.UserResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@CrossOrigin
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser(
            @AuthenticationPrincipal(expression = "username") String username
    ) {
        UserResponse user = userService.getUserByUsername(username);
        return ResponseEntity.ok(
                ApiResponse.success("User fetched successfully", user)
        );
    }
}

