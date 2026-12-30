package com.estatehub.user.service;

import com.estatehub.user.dto.UserDtos.*;
import com.estatehub.user.entity.UserProfile;
import com.estatehub.user.exception.ResourceNotFoundException;
import com.estatehub.user.repository.UserProfileRepository;
import com.estatehub.user.security.JwtAuthenticationFilter.AuthenticatedUser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock private UserProfileRepository repository;
    @InjectMocks private UserService userService;

    @Test
    void createFromEvent_createsProfileWhenMissing() {
        UserRegisteredEvent event = new UserRegisteredEvent(
                5L, "Kiran Rao", "kiran@example.com", "+91-9876543210",
                "AGENT", "Vijayawada", "Amaravati Homes", Instant.now()
        );
        when(repository.findByAuthUserId(5L)).thenReturn(Optional.empty());

        userService.createFromEvent(event);

        verify(repository, times(1)).save(argThat(p ->
                p.getAuthUserId().equals(5L)
                        && "AGENT".equals(p.getRole())
                        && "Amaravati Homes".equals(p.getAgencyName())));
    }

    @Test
    void createFromEvent_isIdempotentWhenProfileExists() {
        UserRegisteredEvent event = new UserRegisteredEvent(
                5L, "Kiran Rao", "kiran@example.com", null, "CUSTOMER", "Vijayawada", null, Instant.now()
        );
        when(repository.findByAuthUserId(5L)).thenReturn(Optional.of(new UserProfile()));

        userService.createFromEvent(event);

        verify(repository, never()).save(any());
    }

    @Test
    void updateMyProfile_updatesFields() {
        AuthenticatedUser user = new AuthenticatedUser(2L, "ravi@estatehub.com", "Ravi Kumar", "AGENT");
        UserProfile existing = new UserProfile();
        existing.setId(1L);
        existing.setAuthUserId(2L);
        existing.setEmail("ravi@estatehub.com");
        existing.setRole("AGENT");

        when(repository.findByAuthUserId(2L)).thenReturn(Optional.of(existing));
        when(repository.save(any(UserProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        UpdateProfileRequest req = new UpdateProfileRequest(
                "Ravi Kumar K", "+91-9848012345", "Vijayawada",
                "Benz Circle", "Senior agent", "Krishna Realty", "AP-RERA-123"
        );
        UserProfileResponse res = userService.updateMyProfile(user, req);

        assertEquals("Ravi Kumar K", res.fullName());
        assertEquals("AP-RERA-123", res.licenseNumber());
    }

    @Test
    void getByAuthUserId_missing_throwsResourceNotFound() {
        when(repository.findByAuthUserId(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> userService.getByAuthUserId(99L));
    }

    @Test
    void getStats_returnsAggregatedCounts() {
        when(repository.count()).thenReturn(10L);
        when(repository.countByRoleIgnoreCase("CUSTOMER")).thenReturn(6L);
        when(repository.countByRoleIgnoreCase("AGENT")).thenReturn(3L);
        when(repository.countByRoleIgnoreCaseAndVerifiedTrue("AGENT")).thenReturn(2L);

        UserStatsResponse stats = userService.getStats();

        assertEquals(10L, stats.totalUsers());
        assertEquals(6L, stats.totalCustomers());
        assertEquals(3L, stats.totalAgents());
        assertEquals(2L, stats.verifiedAgents());
    }
}
