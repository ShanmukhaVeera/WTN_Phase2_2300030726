package com.estatehub.search.service;

import com.estatehub.search.dto.SearchDtos.*;
import com.estatehub.search.entity.PropertySearchDocument;
import com.estatehub.search.repository.PropertySearchRepository;
import jakarta.persistence.criteria.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class SearchService {

    private static final Logger log = LoggerFactory.getLogger(SearchService.class);

    private final PropertySearchRepository repository;
    private final RestClient restClient;
    private final String propertyServiceUrl;

    public SearchService(
            PropertySearchRepository repository,
            @Value("${app.property-service-url:http://localhost:8083}") String propertyServiceUrl) {
        this.repository = repository;
        this.propertyServiceUrl = propertyServiceUrl;
        this.restClient = RestClient.create();
    }

    @Transactional
    public SearchResponse search(
            String keyword,
            String city,
            String locality,
            String propertyType,
            String listingType,
            String status,
            Integer bedrooms,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String furnishing,
            Boolean featured,
            String sortBy,
            int page,
            int size) {

        if (repository.count() == 0) {
            syncFromPropertyService();
        }

        Sort sort = switch (sortBy != null ? sortBy : "newest") {
            case "priceAsc" -> Sort.by(Sort.Direction.ASC, "price");
            case "priceDesc" -> Sort.by(Sort.Direction.DESC, "price");
            case "areaDesc" -> Sort.by(Sort.Direction.DESC, "areaSqFt");
            default -> Sort.by(Sort.Direction.DESC, "indexedAt");
        };

        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 50), sort);

        Specification<PropertySearchDocument> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern),
                        cb.like(cb.lower(root.get("locality")), pattern),
                        cb.like(cb.lower(root.get("city")), pattern),
                        cb.like(cb.lower(root.get("address")), pattern),
                        cb.like(cb.lower(root.get("amenities")), pattern)
                ));
            }
            if (city != null && !city.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("city")), city.trim().toLowerCase()));
            }
            if (locality != null && !locality.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("locality")), "%" + locality.trim().toLowerCase() + "%"));
            }
            if (propertyType != null && !propertyType.isBlank()) {
                predicates.add(cb.equal(cb.upper(root.get("propertyType")), propertyType.trim().toUpperCase()));
            }
            if (listingType != null && !listingType.isBlank()) {
                predicates.add(cb.equal(cb.upper(root.get("listingType")), listingType.trim().toUpperCase()));
            }
            if (status != null && !status.isBlank() && !"ALL".equalsIgnoreCase(status)) {
                predicates.add(cb.equal(cb.upper(root.get("status")), status.trim().toUpperCase()));
            }
            if (bedrooms != null && bedrooms > 0) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("bedrooms"), bedrooms));
            }
            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
            }
            if (furnishing != null && !furnishing.isBlank()) {
                predicates.add(cb.equal(cb.upper(root.get("furnishing")), furnishing.trim().toUpperCase()));
            }
            if (Boolean.TRUE.equals(featured)) {
                predicates.add(cb.isTrue(root.get("featured")));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<PropertySearchDocument> result = repository.findAll(spec, pageable);
        List<PropertySummaryDto> content = result.getContent().stream().map(this::toDto).toList();
        return new SearchResponse(content, result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    @Transactional
    public List<CityCount> getCities() {
        if (repository.count() == 0) {
            syncFromPropertyService();
        }
        return repository.countAvailableByCity().stream()
                .map(row -> new CityCount(String.valueOf(row[0]), ((Number) row[1]).longValue()))
                .toList();
    }

    @Transactional
    public void handlePropertyEvent(PropertyEvent event) {
        if (event == null || event.propertyId() == null) return;
        if ("PROPERTY_DELETED".equalsIgnoreCase(event.eventType())) {
            repository.deleteById(event.propertyId());
            log.info("Removed propertyId={} from search index", event.propertyId());
            return;
        }
        PropertySearchDocument doc = new PropertySearchDocument();
        doc.setPropertyId(event.propertyId());
        doc.setTitle(event.title());
        doc.setDescription(event.description());
        doc.setPropertyType(event.propertyType());
        doc.setListingType(event.listingType());
        doc.setStatus(event.status());
        doc.setPrice(event.price());
        doc.setAreaSqFt(event.areaSqFt());
        doc.setBedrooms(event.bedrooms());
        doc.setBathrooms(event.bathrooms());
        doc.setFurnishing(event.furnishing());
        doc.setAmenities(event.amenities());
        doc.setAddress(event.address());
        doc.setLocality(event.locality());
        doc.setCity(event.city());
        doc.setState(event.state());
        doc.setPincode(event.pincode());
        doc.setLatitude(event.latitude());
        doc.setLongitude(event.longitude());
        doc.setLandmarks(event.landmarks());
        doc.setAgentId(event.agentId());
        doc.setAgentName(event.agentName());
        doc.setAgentEmail(event.agentEmail());
        doc.setAgentPhone(event.agentPhone());
        doc.setVerified(event.verified());
        doc.setFeatured(event.featured());
        doc.setCoverImageUrl(event.coverImageUrl());
        doc.setIndexedAt(Instant.now());
        repository.save(doc);
        log.info("Indexed propertyId={} event={}", event.propertyId(), event.eventType());
    }

    @Transactional
    public int syncFromPropertyService() {
        try {
            List<PropertySummaryDto> properties = restClient.get()
                    .uri(propertyServiceUrl + "/api/properties")
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<PropertySummaryDto>>() {});
            if (properties == null || properties.isEmpty()) return 0;

            repository.deleteAllInBatch();
            for (PropertySummaryDto p : properties) {
                PropertySearchDocument doc = new PropertySearchDocument();
                doc.setPropertyId(p.id());
                doc.setTitle(p.title());
                doc.setDescription(p.description());
                doc.setPropertyType(p.propertyType());
                doc.setListingType(p.listingType());
                doc.setStatus(p.status());
                doc.setPrice(p.price());
                doc.setAreaSqFt(p.areaSqFt());
                doc.setBedrooms(p.bedrooms());
                doc.setBathrooms(p.bathrooms());
                doc.setFurnishing(p.furnishing());
                doc.setAmenities(p.amenities());
                doc.setAddress(p.address());
                doc.setLocality(p.locality());
                doc.setCity(p.city());
                doc.setState(p.state());
                doc.setPincode(p.pincode());
                doc.setLatitude(p.latitude());
                doc.setLongitude(p.longitude());
                doc.setLandmarks(p.landmarks());
                doc.setAgentId(p.agentId());
                doc.setAgentName(p.agentName());
                doc.setAgentEmail(p.agentEmail());
                doc.setAgentPhone(p.agentPhone());
                doc.setVerified(p.verified());
                doc.setFeatured(p.featured());
                doc.setCoverImageUrl(p.coverImageUrl());
                doc.setIndexedAt(Instant.now());
                repository.save(doc);
            }
            log.info("Synced {} properties into SearchService index from PropertyService", properties.size());
            return properties.size();
        } catch (Exception ex) {
            log.warn("Could not sync from PropertyService at {}: {}", propertyServiceUrl, ex.getMessage());
            return 0;
        }
    }

    private PropertySummaryDto toDto(PropertySearchDocument d) {
        return new PropertySummaryDto(
                d.getPropertyId(), d.getTitle(), d.getDescription(), d.getPropertyType(), d.getListingType(),
                d.getStatus(), d.getPrice(), d.getAreaSqFt(), d.getBedrooms(), d.getBathrooms(),
                d.getFurnishing(), d.getAmenities(), d.getAddress(), d.getLocality(), d.getCity(),
                d.getState(), d.getPincode(), d.getLatitude(), d.getLongitude(), d.getLandmarks(),
                d.getAgentId(), d.getAgentName(), d.getAgentEmail(), d.getAgentPhone(),
                d.isVerified(), d.isFeatured(), d.getCoverImageUrl()
        );
    }
}
