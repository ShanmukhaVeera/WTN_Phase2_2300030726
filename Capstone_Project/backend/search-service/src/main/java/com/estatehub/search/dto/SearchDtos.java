package com.estatehub.search.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class SearchDtos {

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

    public record PropertySummaryDto(
            Long id,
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
            String coverImageUrl
    ) {}

    public record SearchResponse(
            List<PropertySummaryDto> content,
            int page,
            int size,
            long totalElements,
            int totalPages
    ) {}

    public record CityCount(String city, long count) {}
}
