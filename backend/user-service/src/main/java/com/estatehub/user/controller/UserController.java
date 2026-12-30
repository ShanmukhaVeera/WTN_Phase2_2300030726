package com.estatehub.user.controller;

import com.estatehub.user.dto.UserDtos.*;
import com.estatehub.user.security.JwtAuthenticationFilter.AuthenticatedUser;
import com.estatehub.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@Tag(name = "User Profiles", description = "Customer & Agent Profile Management and Admin User Controls")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    @Operation(summary = "Get current authenticated user's profile")
    public ResponseEntity<UserProfileResponse> me(@AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(userService.getOrCreateMyProfile(currentUser));
    }

    @PutMapping("/me")
    @Operation(summary = "Update current authenticated user's profile")
    public ResponseEntity<UserProfileResponse> updateMe(
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(userService.updateMyProfile(currentUser, request));
    }

    @GetMapping("/agents")
    @Operation(summary = "List active real estate agents")
    public ResponseEntity<List<UserProfileResponse>> agents() {
        return ResponseEntity.ok(userService.listAgents());
    }

    @GetMapping("/{authUserId}")
    @Operation(summary = "Get user profile by authUserId")
    public ResponseEntity<UserProfileResponse> getById(@PathVariable("authUserId") Long authUserId) {
        return ResponseEntity.ok(userService.getByAuthUserId(authUserId));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin: List all user profiles")
    public ResponseEntity<List<UserProfileResponse>> listAll(
            @RequestParam(value = "role", required = false) String role) {
        return ResponseEntity.ok(userService.listAll(role));
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin: Get user statistics")
    public ResponseEntity<UserStatsResponse> stats() {
        return ResponseEntity.ok(userService.getStats());
    }

    @PatchMapping("/{authUserId}/verify")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin: Verify or unverify an agent")
    public ResponseEntity<UserProfileResponse> verify(
            @PathVariable("authUserId") Long authUserId,
            @RequestBody BooleanFlagRequest request) {
        return ResponseEntity.ok(userService.setVerified(authUserId, request.value()));
    }

    @PatchMapping("/{authUserId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin: Activate or deactivate a user profile")
    public ResponseEntity<UserProfileResponse> status(
            @PathVariable("authUserId") Long authUserId,
            @RequestBody BooleanFlagRequest request) {
        return ResponseEntity.ok(userService.setActive(authUserId, request.value()));
    }
}
