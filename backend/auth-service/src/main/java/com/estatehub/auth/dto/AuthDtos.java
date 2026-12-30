package com.estatehub.auth.dto;

import com.estatehub.auth.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.Map;

public class AuthDtos {

    public record RegisterRequest(
            @NotBlank(message = "Full name is required")
            @Size(min = 2, max = 100, message = "Full name must be 2 to 100 characters")
            String fullName,

            @NotBlank(message = "Email is required")
            @Email(message = "Please enter a valid email address")
            String email,

            @NotBlank(message = "Password is required")
            @Size(min = 6, max = 100, message = "Password must be at least 6 characters")
            String password,

            @Size(max = 20, message = "Phone number is too long")
            String phone,

            @NotNull(message = "Role is required (CUSTOMER or AGENT)")
            Role role,

            String city,
            String agencyName
    ) {}

    public record LoginRequest(
            @NotBlank(message = "Email is required")
            @Email(message = "Please enter a valid email address")
            String email,

            @NotBlank(message = "Password is required")
            String password
    ) {}

    public record UserSummary(
            Long id,
            String fullName,
            String email,
            String phone,
            Role role,
            String city,
            String agencyName,
            boolean active
    ) {}

    public record AuthResponse(
            String token,
            String tokenType,
            long expiresInMs,
            UserSummary user
    ) {}

    public record TokenValidationResponse(
            boolean valid,
            Long userId,
            String email,
            String fullName,
            String role,
            String message
    ) {}

    public record StatusUpdateRequest(
            boolean active
    ) {}

    public record UserRegisteredEvent(
            Long userId,
            String fullName,
            String email,
            String phone,
            String role,
            String city,
            String agencyName,
            Instant timestamp
    ) {}

    public record ErrorResponse(
            Instant timestamp,
            int status,
            String error,
            String message,
            String path,
            Map<String, String> validationErrors
    ) {}
}
