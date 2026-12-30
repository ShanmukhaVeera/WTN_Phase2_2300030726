package com.estatehub.user.repository;

import com.estatehub.user.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {
    Optional<UserProfile> findByAuthUserId(Long authUserId);
    Optional<UserProfile> findByEmailIgnoreCase(String email);
    List<UserProfile> findByRoleIgnoreCase(String role);
    List<UserProfile> findByRoleIgnoreCaseAndActiveTrue(String role);
    long countByRoleIgnoreCase(String role);
    long countByRoleIgnoreCaseAndVerifiedTrue(String role);
}
