package com.estatehub.visit.controller;

import com.estatehub.visit.dto.VisitDtos.*;
import com.estatehub.visit.security.JwtAuthenticationFilter.AuthenticatedUser;
import com.estatehub.visit.service.VisitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/visits")
@Tag(name = "Site Visits", description = "Schedule and manage property site visits")
public class VisitController {

    private final VisitService service;
    public VisitController(VisitService service) { this.service = service; }

    @PostMapping
    @Operation(summary = "Schedule a new site visit with the property agent")
    public ResponseEntity<VisitResponse> schedule(
            @Valid @RequestBody ScheduleVisitRequest request,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.schedule(request, currentUser));
    }

    @GetMapping("/mine")
    @Operation(summary = "List site visits for the authenticated user")
    public ResponseEntity<List<VisitResponse>> mine(@AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(service.listMine(currentUser));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin: List all site visits")
    public ResponseEntity<List<VisitResponse>> listAll() {
        return ResponseEntity.ok(service.listAll());
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin: Site visit statistics")
    public ResponseEntity<VisitStatsResponse> stats() {
        return ResponseEntity.ok(service.getStats());
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update visit status (confirm, reschedule, complete, cancel)")
    public ResponseEntity<VisitResponse> updateStatus(
            @PathVariable("id") Long id,
            @Valid @RequestBody UpdateVisitStatusRequest request,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(service.updateStatus(id, request, currentUser));
    }
}
