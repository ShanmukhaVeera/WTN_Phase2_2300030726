package com.estatehub.property.controller;

import com.estatehub.property.dto.PropertyDtos.*;
import com.estatehub.property.security.JwtAuthenticationFilter.AuthenticatedUser;
import com.estatehub.property.service.PropertyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/properties")
@Tag(name = "Properties", description = "Property Listing CRUD, Image Upload, Location Details and Admin Verification")
public class PropertyController {

    private final PropertyService propertyService;

    public PropertyController(PropertyService propertyService) {
        this.propertyService = propertyService;
    }

    @GetMapping
    @Operation(summary = "List all properties")
    public ResponseEntity<List<PropertyResponse>> listAll() {
        return ResponseEntity.ok(propertyService.listAll());
    }

    @GetMapping("/featured")
    @Operation(summary = "List featured available properties")
    public ResponseEntity<List<PropertyResponse>> featured() {
        return ResponseEntity.ok(propertyService.listFeatured());
    }

    @GetMapping("/mine")
    @PreAuthorize("hasAnyRole('AGENT','ADMIN')")
    @Operation(summary = "Agent: List my property listings")
    public ResponseEntity<List<PropertyResponse>> mine(@AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(propertyService.listByAgent(currentUser.userId()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get property details by ID")
    public ResponseEntity<PropertyResponse> getById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(propertyService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('AGENT','ADMIN')")
    @Operation(summary = "Agent/Admin: Create a new property listing")
    public ResponseEntity<PropertyResponse> create(
            @Valid @RequestBody PropertyRequest request,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED).body(propertyService.create(request, currentUser));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('AGENT','ADMIN')")
    @Operation(summary = "Agent/Admin: Update a property listing")
    public ResponseEntity<PropertyResponse> update(
            @PathVariable("id") Long id,
            @Valid @RequestBody PropertyRequest request,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(propertyService.update(id, request, currentUser));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('AGENT','ADMIN')")
    @Operation(summary = "Agent/Admin: Update property status (AVAILABLE, UNDER_OFFER, RENTED, SOLD, INACTIVE)")
    public ResponseEntity<PropertyResponse> updateStatus(
            @PathVariable("id") Long id,
            @Valid @RequestBody StatusChangeRequest request,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(propertyService.updateStatus(id, request.status(), currentUser));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('AGENT','ADMIN')")
    @Operation(summary = "Agent/Admin: Delete a property listing")
    public ResponseEntity<Void> delete(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        propertyService.delete(id, currentUser);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/{id}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('AGENT','ADMIN')")
    @Operation(summary = "Agent/Admin: Upload one or more property images")
    public ResponseEntity<List<PropertyImageResponse>> uploadImages(
            @PathVariable("id") Long id,
            @RequestParam("files") MultipartFile[] files,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED).body(propertyService.uploadImages(id, files, currentUser));
    }

    @DeleteMapping("/{id}/images/{imageId}")
    @PreAuthorize("hasAnyRole('AGENT','ADMIN')")
    @Operation(summary = "Agent/Admin: Delete a property image")
    public ResponseEntity<Void> deleteImage(
            @PathVariable("id") Long id,
            @PathVariable("imageId") Long imageId,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        propertyService.deleteImage(id, imageId, currentUser);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/images/{filename:.+}")
    @Operation(summary = "Serve uploaded property image")
    public ResponseEntity<Resource> serveImage(@PathVariable("filename") String filename) {
        Resource file = propertyService.loadImageAsResource(filename);
        String contentType = "image/jpeg";
        try {
            String probed = Files.probeContentType(Paths.get(filename));
            if (probed != null) contentType = probed;
        } catch (Exception ignored) {}
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CACHE_CONTROL, "max-age=86400")
                .body(file);
    }

    @GetMapping("/admin/stats")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin: Property and transaction statistics")
    public ResponseEntity<PropertyStatsResponse> stats() {
        return ResponseEntity.ok(propertyService.getStats());
    }

    @PatchMapping("/admin/{id}/verify")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin: Verify or unverify a property")
    public ResponseEntity<PropertyResponse> verify(
            @PathVariable("id") Long id,
            @RequestBody BooleanFlagRequest request) {
        return ResponseEntity.ok(propertyService.setVerified(id, request.value()));
    }

    @PatchMapping("/admin/{id}/featured")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin: Mark or unmark property as featured")
    public ResponseEntity<PropertyResponse> featuredFlag(
            @PathVariable("id") Long id,
            @RequestBody BooleanFlagRequest request) {
        return ResponseEntity.ok(propertyService.setFeatured(id, request.value()));
    }

    @PostMapping("/admin/reindex")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin: Re-publish all properties to Kafka for SearchService sync")
    public ResponseEntity<Map<String, Object>> reindex() {
        int count = propertyService.publishAllForReindex();
        return ResponseEntity.ok(Map.of("published", count, "message", "Property sync events published to Kafka"));
    }
}
