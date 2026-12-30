package com.estatehub.property.controller;

import com.estatehub.property.dto.PropertyDtos.*;
import com.estatehub.property.security.JwtAuthenticationFilter.AuthenticatedUser;
import com.estatehub.property.service.TransactionService;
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
@RequestMapping("/api/transactions")
@Tag(name = "Rental & Sale Transactions", description = "Manage property sale and rental agreements")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('AGENT','ADMIN')")
    @Operation(summary = "Agent/Admin: Create a rental or sale transaction")
    public ResponseEntity<TransactionResponse> create(
            @Valid @RequestBody CreateTransactionRequest request,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transactionService.create(request, currentUser));
    }

    @GetMapping("/mine")
    @Operation(summary = "List transactions visible to the authenticated user")
    public ResponseEntity<List<TransactionResponse>> mine(@AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(transactionService.listMyTransactions(currentUser));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin: List all rental and sale transactions")
    public ResponseEntity<List<TransactionResponse>> listAll() {
        return ResponseEntity.ok(transactionService.listAll());
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('AGENT','ADMIN')")
    @Operation(summary = "Agent/Admin: Update transaction status (marks property RENTED/SOLD on completion)")
    public ResponseEntity<TransactionResponse> updateStatus(
            @PathVariable("id") Long id,
            @Valid @RequestBody UpdateTransactionStatusRequest request,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(transactionService.updateStatus(id, request, currentUser));
    }
}
