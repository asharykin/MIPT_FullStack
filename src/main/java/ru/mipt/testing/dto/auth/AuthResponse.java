package ru.mipt.testing.dto.auth;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthResponse {
    private String token;
    private String type;
    private Long userId;
    private String username;
    private String email;
    private String role;
}
