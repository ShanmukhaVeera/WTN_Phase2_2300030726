package com.estatehub.auth.service;

import com.estatehub.auth.dto.AuthDtos.*;
import com.estatehub.auth.entity.Role;
import com.estatehub.auth.entity.UserCredential;
import com.estatehub.auth.exception.ApiException;
import com.estatehub.auth.kafka.AuthEventProducer;
import com.estatehub.auth.repository.UserCredentialRepository;
import com.estatehub.auth.security.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserCredentialRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthEventProducer eventProducer;

    public AuthService(
            UserCredentialRepository repository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthEventProducer eventProducer) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.eventProducer = eventProducer;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (request.role() == Role.ADMIN) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Admin self-registration is not allowed");
        }
        String normalizedEmail = request.email().trim().toLowerCase();
        if (repository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists");
        }

        UserCredential user = new UserCredential();
        user.setFullName(request.fullName().trim());
        user.setEmail(normalizedEmail);
        user.setPhone(request.phone() != null ? request.phone().trim() : null);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        user.setCity(request.city() != null ? request.city().trim() : null);
        user.setAgencyName(request.agencyName() != null ? request.agencyName().trim() : null);
        user.setActive(true);

        UserCredential saved = repository.save(user);
        log.info("Registered new user id={} email={} role={}", saved.getId(), saved.getEmail(), saved.getRole());

        eventProducer.publishUserRegistered(new UserRegisteredEvent(
                saved.getId(),
                saved.getFullName(),
                saved.getEmail(),
                saved.getPhone(),
                saved.getRole().name(),
                saved.getCity(),
                saved.getAgencyName(),
                Instant.now()
        ));

        String token = jwtService.generateToken(saved);
        return new AuthResponse(token, "Bearer", jwtService.getExpirationMs(), toSummary(saved));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        UserCredential user = repository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        if (!user.isActive()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Your account has been deactivated. Contact support.");
        }

        log.info("User logged in id={} email={} role={}", user.getId(), user.getEmail(), user.getRole());
        String token = jwtService.generateToken(user);
        return new AuthResponse(token, "Bearer", jwtService.getExpirationMs(), toSummary(user));
    }

    @Transactional(readOnly = true)
    public TokenValidationResponse validateToken(String token) {
        try {
            Claims claims = jwtService.parseClaims(token);
            return new TokenValidationResponse(
                    true,
                    claims.get("userId", Number.class).longValue(),
                    claims.getSubject(),
                    String.valueOf(claims.get("fullName")),
                    String.valueOf(claims.get("role")),
                    "Token is valid"
            );
        } catch (JwtException | IllegalArgumentException ex) {
            return new TokenValidationResponse(false, null, null, null, null, "Invalid or expired token");
        }
    }

    @Transactional(readOnly = true)
    public UserSummary getCurrentUser(Long userId) {
        UserCredential user = repository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        return toSummary(user);
    }

    @Transactional(readOnly = true)
    public List<UserSummary> listAllUsers() {
        return repository.findAll().stream().map(this::toSummary).toList();
    }

    @Transactional
    public UserSummary updateUserStatus(Long userId, boolean active) {
        UserCredential user = repository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        user.setActive(active);
        UserCredential saved = repository.save(user);
        log.info("Admin updated user id={} active={}", saved.getId(), active);
        return toSummary(saved);
    }

    private UserSummary toSummary(UserCredential u) {
        return new UserSummary(
                u.getId(),
                u.getFullName(),
                u.getEmail(),
                u.getPhone(),
                u.getRole(),
                u.getCity(),
                u.getAgencyName(),
                u.isActive()
        );
    }
}
