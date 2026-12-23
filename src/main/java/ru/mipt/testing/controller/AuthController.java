package ru.mipt.testing.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.mipt.testing.dto.auth.AuthResponse;
import ru.mipt.testing.dto.auth.LoginRequest;
import ru.mipt.testing.dto.auth.RegisterRequest;
import ru.mipt.testing.security.JwtService;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final JwtService jwtService;

    public AuthController(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        String role = request.getRole() != null ? request.getRole() : "ROLE_USER";

        AuthResponse response = new AuthResponse();
        response.setToken(jwtService.generateToken(request.getUsername(), role));
        response.setType("Bearer");
        response.setUserId(1L);
        response.setUsername(request.getUsername());
        response.setEmail(request.getEmail());
        response.setRole(role);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        String role = "admin".equalsIgnoreCase(request.getUsername()) ? "ROLE_ADMIN" : "ROLE_USER";

        AuthResponse response = new AuthResponse();
        response.setToken(jwtService.generateToken(request.getUsername(), role));
        response.setType("Bearer");
        response.setUserId(1L);
        response.setUsername(request.getUsername());
        response.setEmail(request.getUsername() + "@phystech.edu");
        response.setRole(role);

        return ResponseEntity.ok(response);
    }
}
