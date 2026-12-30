package com.estatehub.property.dto;

import com.estatehub.property.entity.Property.ListingType;
import com.estatehub.property.entity.Property.PropertyStatus;
import com.estatehub.property.entity.Property.PropertyType;
import com.estatehub.property.entity.PropertyTransaction.TransactionStatus;
import com.estatehub.property.entity.PropertyTransaction.TransactionType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class PropertyDtos {

    public record PropertyRequest(
            @NotBlank(message = "Title is required")
            @Size(min = 5, max = 180, message = "Title must be 5 to 180 characters")
            String title,

            @NotBlank(message = "Description is required")
            @Size(min = 10, message = "Description must be at least 10 characters")
            String description,

            @NotNull(message = "Property type is required")
            PropertyType propertyType,

            @NotNull(message = "Listing type is required")
            ListingType listingType,

            @NotNull(message = "Price is required")
            @DecimalMin(value = "1000", message = "Price must be at least 1000")
            BigDecimal price,

            @NotNull(message = "Area (sq ft) is required")
            @Min(value = 100, message = "Area must be at least 100 sq ft")
            Integer areaSqFt,

            @Min(0) @Max(20)
            Integer bedrooms,

            @Min(0) @Max(20)
            Integer bathrooms,

            Integer floorNumber,
            Integer totalFloors,
            String furnishing,
            String facing,
            Integer parkingSpaces,
            String amenities,

            @NotBlank(message = "Address is required")
            String address,

            @NotBlank(message = "Locality is required")
            String locality,

            @NotBlank(message = "City is required")
            String city,

            @NotBlank(message = "State is required")
            String state,

            @Pattern(regexp = "^$|^[0-9]{6}$", message = "Pincode must be 6 digits")
            String pincode,

            Double latitude,
            Double longitude,
            String landmarks,
            String agentPhone,
            String initialImageUrl
    ) {}

    public record PropertyImageResponse(
            Long id,
            String imageUrl,
            String fileName,
            boolean coverImage,
            Instant uploadedAt
    ) {}

    public record PropertyResponse(
            Long id,
            String title,
            String description,
            PropertyType propertyType,
            ListingType listingType,
            PropertyStatus status,
            BigDecimal price,
            Integer areaSqFt,
            Integer bedrooms,
            Integer bathrooms,
            Integer floorNumber,
            Integer totalFloors,
            String furnishing,
            String facing,
            Integer parkingSpaces,
            String amenities,
            String address,
            String locality,
            String city,
            String state,
            String pincode,
            Double latitude,
            Double longitude,
            String landmarks,
            Long agentId,
            String agentName,
            String agentEmail,
            String agentPhone,
            boolean verified,
            boolean featured,
            String coverImageUrl,
            List<PropertyImageResponse> images,
            Instant createdAt,
            Instant updatedAt
    ) {}

    public record StatusChangeRequest(@NotNull PropertyStatus status) {}
    public record BooleanFlagRequest(boolean value) {}

    public record CreateTransactionRequest(
            @NotNull(message = "Property ID is required")
            Long propertyId,
            @NotNull(message = "Customer ID is required")
            Long customerId,
            @NotBlank(message = "Customer name is required")
            String customerName,
            @NotBlank(message = "Customer email is required")
            @Email
            String customerEmail,
            @NotNull(message = "Transaction type is required")
            TransactionType transactionType,
            @NotNull(message = "Agreed amount is required")
            @DecimalMin("1000")
            BigDecimal agreedAmount,
            BigDecimal securityDeposit,
            LocalDate startDate,
            LocalDate endDate,
            String notes
    ) {}

    public record UpdateTransactionStatusRequest(
            @NotNull TransactionStatus status,
            String notes
    ) {}

    public record TransactionResponse(
            Long id,
            Long propertyId,
            String propertyTitle,
            Long agentId,
            String agentName,
            Long customerId,
            String customerName,
            String customerEmail,
            TransactionType transactionType,
            TransactionStatus status,
            BigDecimal agreedAmount,
            BigDecimal securityDeposit,
            LocalDate startDate,
            LocalDate endDate,
            String notes,
            String referenceNumber,
            Instant createdAt,
            Instant updatedAt
    ) {}

    public record PropertyStatsResponse(
            long totalProperties,
            long availableProperties,
            long rentedProperties,
            long soldProperties,
            long verifiedProperties,
            long saleListings,
            long rentListings,
            long completedTransactions,
            long activeTransactions
    ) {}

    public record PropertyEvent(
            String eventType,
            Long propertyId,
            String title,
            String description,
            String propertyType,
            String listingType,
            String status,
            BigDecimal price,
            Integer areaSqFt,
            Integer bedrooms,
            Integer bathrooms,
            String furnishing,
            String amenities,
            String address,
            String locality,
            String city,
            String state,
            String pincode,
            Double latitude,
            Double longitude,
            String landmarks,
            Long agentId,
            String agentName,
            String agentEmail,
            String agentPhone,
            boolean verified,
            boolean featured,
            String coverImageUrl,
            Instant timestamp
    ) {}

    public record TransactionEvent(
            String eventType,
            Long transactionId,
            String referenceNumber,
            Long propertyId,
            String propertyTitle,
            Long agentId,
            String agentName,
            Long customerId,
            String customerName,
            String customerEmail,
            String transactionType,
            String status,
            BigDecimal agreedAmount,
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
