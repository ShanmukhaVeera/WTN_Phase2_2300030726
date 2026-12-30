package com.estatehub.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.Map;

public class UserDtos {

    public record UpdateProfileRequest(
            @NotBlank(message = "Full name is required")
            @Size(min = 2, max = 100, message = "Full name must be 2 to 100 characters")
            String fullName,
            @Size(max = 20)
            String phone,
            @Size(max = 100)
            String city,
            @Size(max = 300)
            String address,
            @Size(max = 500)
            String bio,
            @Size(max = 120)
            String agencyName,
            @Size(max = 60)
            String licenseNumber
    ) {}

    public record BooleanFlagRequest(boolean value) {}

    public record UserProfileResponse(
            Long id,
            Long authUserId,
            String fullName,
            String email,
            String phone,
            String role,
            String city,
            String address,
            String bio,
            String agencyName,
            String licenseNumber,
            boolean verified,
            boolean active,
            Instant createdAt,
            Instant updatedAt
    ) {}

    public record UserStatsResponse(
            long totalUsers,
            long totalCustomers,
            long totalAgents,
            long verifiedAgents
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
