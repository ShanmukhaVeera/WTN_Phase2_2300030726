package com.estatehub.enquiry.dto;

import com.estatehub.enquiry.entity.PropertyEnquiry.EnquiryStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.Map;

public class EnquiryDtos {

    public record CreateEnquiryRequest(
            @NotNull(message = "Property ID is required")
            Long propertyId,
            @NotBlank(message = "Property title is required")
            String propertyTitle,
            String propertyCity,
            @NotNull(message = "Agent ID is required")
            Long agentId,
            @NotBlank(message = "Agent name is required")
            String agentName,
            @Size(max = 25)
            String customerPhone,
            @NotBlank(message = "Message is required")
            @Size(min = 5, max = 1000, message = "Message must be 5 to 1000 characters")
            String message
    ) {}

    public record RespondEnquiryRequest(
            @NotBlank(message = "Response message is required")
            @Size(min = 2, max = 1000)
            String agentResponse,
            EnquiryStatus status
    ) {}

    public record EnquiryResponse(
            Long id,
            Long propertyId,
            String propertyTitle,
            String propertyCity,
            Long agentId,
            String agentName,
            Long customerId,
            String customerName,
            String customerEmail,
            String customerPhone,
            String message,
            String agentResponse,
            EnquiryStatus status,
            Instant createdAt,
            Instant updatedAt
    ) {}

    public record EnquiryStatsResponse(
            long totalEnquiries,
            long openEnquiries,
            long respondedEnquiries,
            long closedEnquiries
    ) {}

    public record EnquiryEvent(
            String eventType,
            Long enquiryId,
            Long propertyId,
            String propertyTitle,
            Long agentId,
            String agentName,
            Long customerId,
            String customerName,
            String status,
            String message,
            String agentResponse,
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
