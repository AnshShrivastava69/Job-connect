package com.jobconnect.auth;

import com.jobconnect.auth.dto.AuthResponse;
import com.jobconnect.auth.dto.LoginRequest;
import com.jobconnect.auth.dto.RegisterRequest;
import com.jobconnect.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * AuthController — handles HTTP requests for authentication.
 *
 * Endpoints:
 * POST /api/auth/register  → Register new user
 * POST /api/auth/login     → Login and get JWT token
 *
 * @RestController  = handles HTTP + returns JSON
 * @RequestMapping  = base URL prefix
 * @Valid           = triggers Bean Validation on request body
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request) {

        AuthResponse response = authService.register(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully", response));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }
}
