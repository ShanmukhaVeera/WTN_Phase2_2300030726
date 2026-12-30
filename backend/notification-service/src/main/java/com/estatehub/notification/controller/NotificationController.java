package com.estatehub.notification.controller;

import com.estatehub.notification.entity.NotificationRecord;
import com.estatehub.notification.security.JwtAuthenticationFilter.AuthenticatedUser;
import com.estatehub.notification.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notifications", description = "Kafka-driven notifications & event audit log")
public class NotificationController {

    private final NotificationService service;
    public NotificationController(NotificationService service) { this.service = service; }

    @GetMapping("/mine")
    @Operation(summary = "Get current user's notifications")
    public ResponseEntity<List<NotificationRecord>> mine(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(service.getForUser(user.userId()));
    }

    @GetMapping("/unread-count")
    @Operation(summary = "Get unread notification count")
    public ResponseEntity<Map<String, Long>> unreadCount(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(Map.of("unreadCount", service.getUnreadCount(user.userId())));
    }

    @PatchMapping("/{id}/read")
    @Operation(summary = "Mark a notification as read")
    public ResponseEntity<NotificationRecord> markRead(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(service.markRead(id, user.userId(), "ADMIN".equalsIgnoreCase(user.role())));
    }

    @PatchMapping("/read-all")
    @Operation(summary = "Mark all notifications as read")
    public ResponseEntity<Map<String, Integer>> markAllRead(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(Map.of("updated", service.markAllRead(user.userId())));
    }

    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin: View all Kafka event notifications across the platform")
    public ResponseEntity<List<NotificationRecord>> all() {
        return ResponseEntity.ok(service.getAll());
    }
}
