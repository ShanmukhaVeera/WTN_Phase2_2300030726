package com.estatehub.enquiry.controller;

import com.estatehub.enquiry.dto.EnquiryDtos.*;
import com.estatehub.enquiry.security.JwtAuthenticationFilter.AuthenticatedUser;
import com.estatehub.enquiry.service.EnquiryService;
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
@RequestMapping("/api/enquiries")
@Tag(name = "Property Enquiries", description = "Customer property enquiries and agent responses")
public class EnquiryController {

    private final EnquiryService service;
    public EnquiryController(EnquiryService service) { this.service = service; }

    @PostMapping
    @Operation(summary = "Submit an enquiry for a property")
    public ResponseEntity<EnquiryResponse> create(
            @Valid @RequestBody CreateEnquiryRequest request,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request, currentUser));
    }

    @GetMapping("/mine")
    @Operation(summary = "List enquiries for the authenticated user (customer, agent, or admin)")
    public ResponseEntity<List<EnquiryResponse>> mine(@AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(service.listMine(currentUser));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin: List all enquiries")
    public ResponseEntity<List<EnquiryResponse>> listAll() {
        return ResponseEntity.ok(service.listAll());
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin: Enquiry statistics")
    public ResponseEntity<EnquiryStatsResponse> stats() {
        return ResponseEntity.ok(service.getStats());
    }

    @PatchMapping("/{id}/respond")
    @PreAuthorize("hasAnyRole('AGENT','ADMIN')")
    @Operation(summary = "Agent/Admin: Respond to a property enquiry")
    public ResponseEntity<EnquiryResponse> respond(
            @PathVariable("id") Long id,
            @Valid @RequestBody RespondEnquiryRequest request,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(service.respond(id, request, currentUser));
    }

    @PatchMapping("/{id}/close")
    @Operation(summary = "Close an enquiry")
    public ResponseEntity<EnquiryResponse> close(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(service.close(id, currentUser));
    }
}
