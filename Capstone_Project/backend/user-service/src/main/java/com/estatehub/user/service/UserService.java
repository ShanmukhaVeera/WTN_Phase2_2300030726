package com.estatehub.user.service;

import com.estatehub.user.dto.UserDtos.*;
import com.estatehub.user.entity.UserProfile;
import com.estatehub.user.exception.ResourceNotFoundException;
import com.estatehub.user.repository.UserProfileRepository;
import com.estatehub.user.security.JwtAuthenticationFilter.AuthenticatedUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserProfileRepository repository;

    public UserService(UserProfileRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public UserProfileResponse getOrCreateMyProfile(AuthenticatedUser currentUser) {
        UserProfile profile = repository.findByAuthUserId(currentUser.userId())
                .orElseGet(() -> {
                    UserProfile created = new UserProfile();
                    created.setAuthUserId(currentUser.userId());
                    created.setFullName(currentUser.fullName());
                    created.setEmail(currentUser.email());
                    created.setRole(currentUser.role());
                    created.setVerified("ADMIN".equalsIgnoreCase(currentUser.role()));
                    created.setActive(true);
                    return repository.save(created);
                });
        return toResponse(profile);
    }

    @Transactional
    public UserProfileResponse updateMyProfile(AuthenticatedUser currentUser, UpdateProfileRequest request) {
        UserProfile profile = repository.findByAuthUserId(currentUser.userId())
                .orElseGet(() -> {
                    UserProfile created = new UserProfile();
                    created.setAuthUserId(currentUser.userId());
                    created.setEmail(currentUser.email());
                    created.setRole(currentUser.role());
                    return created;
                });
        profile.setFullName(request.fullName().trim());
        profile.setPhone(request.phone());
        profile.setCity(request.city());
        profile.setAddress(request.address());
        profile.setBio(request.bio());
        profile.setAgencyName(request.agencyName());
        profile.setLicenseNumber(request.licenseNumber());
        return toResponse(repository.save(profile));
    }

    @Transactional
    public void createFromEvent(UserRegisteredEvent event) {
        if (repository.findByAuthUserId(event.userId()).isPresent()) {
            return;
        }
        UserProfile profile = new UserProfile();
        profile.setAuthUserId(event.userId());
        profile.setFullName(event.fullName());
        profile.setEmail(event.email());
        profile.setPhone(event.phone());
        profile.setRole(event.role());
        profile.setCity(event.city());
        profile.setAgencyName(event.agencyName());
        profile.setVerified("ADMIN".equalsIgnoreCase(event.role()));
        profile.setActive(true);
        repository.save(profile);
        log.info("Synced UserProfile from Kafka event for authUserId={} role={}", event.userId(), event.role());
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getByAuthUserId(Long authUserId) {
        return repository.findByAuthUserId(authUserId)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("User profile not found for id: " + authUserId));
    }

    @Transactional(readOnly = true)
    public List<UserProfileResponse> listAgents() {
        return repository.findByRoleIgnoreCaseAndActiveTrue("AGENT").stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<UserProfileResponse> listAll(String role) {
        List<UserProfile> list = (role != null && !role.isBlank())
                ? repository.findByRoleIgnoreCase(role.trim())
                : repository.findAll();
        return list.stream().map(this::toResponse).toList();
    }

    @Transactional
    public UserProfileResponse setVerified(Long authUserId, boolean verified) {
        UserProfile profile = repository.findByAuthUserId(authUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User profile not found for id: " + authUserId));
        profile.setVerified(verified);
        return toResponse(repository.save(profile));
    }

    @Transactional
    public UserProfileResponse setActive(Long authUserId, boolean active) {
        UserProfile profile = repository.findByAuthUserId(authUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User profile not found for id: " + authUserId));
        profile.setActive(active);
        return toResponse(repository.save(profile));
    }

    @Transactional(readOnly = true)
    public UserStatsResponse getStats() {
        return new UserStatsResponse(
                repository.count(),
                repository.countByRoleIgnoreCase("CUSTOMER"),
                repository.countByRoleIgnoreCase("AGENT"),
                repository.countByRoleIgnoreCaseAndVerifiedTrue("AGENT")
        );
    }

    private UserProfileResponse toResponse(UserProfile p) {
        return new UserProfileResponse(
                p.getId(), p.getAuthUserId(), p.getFullName(), p.getEmail(), p.getPhone(),
                p.getRole(), p.getCity(), p.getAddress(), p.getBio(), p.getAgencyName(),
                p.getLicenseNumber(), p.isVerified(), p.isActive(), p.getCreatedAt(), p.getUpdatedAt()
        );
    }
}
