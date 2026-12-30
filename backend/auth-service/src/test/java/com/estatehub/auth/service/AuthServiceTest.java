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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserCredentialRepository repository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;
    @Mock private AuthEventProducer eventProducer;

    @InjectMocks private AuthService authService;

    @Test
    void registerCustomer_success_publishesKafkaEventAndReturnsJwt() {
        RegisterRequest req = new RegisterRequest(
                "Arjun Reddy", "arjun@example.com", "Secret@123", "+91-9999999999",
                Role.CUSTOMER, "Vijayawada", null
        );
        when(repository.existsByEmailIgnoreCase("arjun@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Secret@123")).thenReturn("hashed-pw");
        when(repository.save(any(UserCredential.class))).thenAnswer(inv -> {
            UserCredential u = inv.getArgument(0);
            u.setId(10L);
            return u;
        });
        when(jwtService.generateToken(any(UserCredential.class))).thenReturn("jwt-token-123");
        when(jwtService.getExpirationMs()).thenReturn(86400000L);

        AuthResponse res = authService.register(req);

        assertEquals("jwt-token-123", res.token());
        assertEquals("Bearer", res.tokenType());
        assertEquals(Role.CUSTOMER, res.user().role());
        assertEquals("arjun@example.com", res.user().email());
        verify(eventProducer, times(1)).publishUserRegistered(any(UserRegisteredEvent.class));
    }

    @Test
    void registerAdmin_throwsBadRequest() {
        RegisterRequest req = new RegisterRequest(
                "Hacker", "admin2@example.com", "Secret@123", null, Role.ADMIN, "Vijayawada", null
        );

        ApiException ex = assertThrows(ApiException.class, () -> authService.register(req));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        verifyNoInteractions(repository, eventProducer);
    }

    @Test
    void registerDuplicateEmail_throwsConflict() {
        RegisterRequest req = new RegisterRequest(
                "Ravi", "ravi@example.com", "Secret@123", null, Role.AGENT, "Vijayawada", "Krishna Realty"
        );
        when(repository.existsByEmailIgnoreCase("ravi@example.com")).thenReturn(true);

        ApiException ex = assertThrows(ApiException.class, () -> authService.register(req));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(repository, never()).save(any());
    }

    @Test
    void login_success_returnsToken() {
        UserCredential user = new UserCredential();
        user.setId(2L);
        user.setFullName("Ravi Kumar");
        user.setEmail("ravi@example.com");
        user.setPassword("hashed-pw");
        user.setRole(Role.AGENT);
        user.setActive(true);

        when(repository.findByEmailIgnoreCase("ravi@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Agent@123", "hashed-pw")).thenReturn(true);
        when(jwtService.generateToken(user)).thenReturn("agent-jwt");
        when(jwtService.getExpirationMs()).thenReturn(86400000L);

        AuthResponse res = authService.login(new LoginRequest("ravi@example.com", "Agent@123"));

        assertEquals("agent-jwt", res.token());
        assertEquals(2L, res.user().id());
    }

    @Test
    void login_wrongPassword_throwsUnauthorized() {
        UserCredential user = new UserCredential();
        user.setEmail("ravi@example.com");
        user.setPassword("hashed-pw");
        user.setActive(true);

        when(repository.findByEmailIgnoreCase("ravi@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hashed-pw")).thenReturn(false);

        ApiException ex = assertThrows(ApiException.class,
                () -> authService.login(new LoginRequest("ravi@example.com", "wrong")));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());
    }

    @Test
    void login_deactivatedUser_throwsForbidden() {
        UserCredential user = new UserCredential();
        user.setEmail("blocked@example.com");
        user.setPassword("hashed-pw");
        user.setActive(false);

        when(repository.findByEmailIgnoreCase("blocked@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Pass@123", "hashed-pw")).thenReturn(true);

        ApiException ex = assertThrows(ApiException.class,
                () -> authService.login(new LoginRequest("blocked@example.com", "Pass@123")));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
    }

    @Test
    void validateToken_validAndInvalid() {
        Claims claims = mock(Claims.class);
        when(claims.get("userId", Number.class)).thenReturn(4L);
        when(claims.getSubject()).thenReturn("arjun@estatehub.com");
        when(claims.get("fullName")).thenReturn("Arjun Reddy");
        when(claims.get("role")).thenReturn("CUSTOMER");
        when(jwtService.parseClaims("good-token")).thenReturn(claims);
        when(jwtService.parseClaims("bad-token")).thenThrow(new JwtException("expired"));

        TokenValidationResponse validRes = authService.validateToken("good-token");
        TokenValidationResponse invalidRes = authService.validateToken("bad-token");

        assertTrue(validRes.valid());
        assertEquals(4L, validRes.userId());
        assertEquals("CUSTOMER", validRes.role());
        assertFalse(invalidRes.valid());
    }
}
