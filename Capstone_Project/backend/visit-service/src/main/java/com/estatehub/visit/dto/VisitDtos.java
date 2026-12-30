package com.estatehub.visit.dto;

import com.estatehub.visit.entity.SiteVisit.VisitStatus;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;

public class VisitDtos {

    public record ScheduleVisitRequest(
            @NotNull(message = "Property ID is required")
            Long propertyId,
            @NotBlank(message = "Property title is required")
            String propertyTitle,
            String propertyLocality,
            String propertyCity,
            @NotNull(message = "Agent ID is required")
            Long agentId,
            @NotBlank(message = "Agent name is required")
            String agentName,
            String agentEmail,
            @Size(max = 25)
            String customerPhone,
            @NotNull(message = "Visit date is required")
            @FutureOrPresent(message = "Visit date cannot be in the past")
            LocalDate visitDate,
            @NotBlank(message = "Time slot is required")
            String timeSlot,
            @Size(max = 600)
            String notes
    ) {}

    public record UpdateVisitStatusRequest(
            @NotNull(message = "Status is required")
            VisitStatus status,
            LocalDate rescheduledDate,
            String rescheduledSlot,
            @Size(max = 600)
            String agentRemarks
    ) {}

    public record VisitResponse(
            Long id,
            Long propertyId,
            String propertyTitle,
            String propertyLocality,
            String propertyCity,
            Long agentId,
            String agentName,
            String agentEmail,
            Long customerId,
            String customerName,
            String customerEmail,
            String customerPhone,
            LocalDate visitDate,
            String timeSlot,
            String notes,
            String agentRemarks,
            VisitStatus status,
            Instant createdAt,
            Instant updatedAt
    ) {}

    public record VisitStatsResponse(
            long totalVisits,
            long pendingVisits,
            long confirmedVisits,
            long completedVisits,
            long cancelledVisits
    ) {}

    public record VisitEvent(
            String eventType,
            Long visitId,
            Long propertyId,
            String propertyTitle,
            String propertyCity,
            Long agentId,
            String agentName,
            Long customerId,
            String customerName,
            LocalDate visitDate,
            String timeSlot,
            String status,
            String remarks,
            Instant timestamp
    ) {}

    public record ErrorResponse(
            Instant timestamp,
            int status,
            String error,
            String message,
            String path,
            Map<String, String> validationErrors
    ) {}
}
