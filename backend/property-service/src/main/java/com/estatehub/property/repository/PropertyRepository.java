package com.estatehub.property.repository;

import com.estatehub.property.entity.Property;
import com.estatehub.property.entity.Property.ListingType;
import com.estatehub.property.entity.Property.PropertyStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PropertyRepository extends JpaRepository<Property, Long> {
    List<Property> findByAgentIdOrderByCreatedAtDesc(Long agentId);
    List<Property> findByFeaturedTrueAndStatusOrderByCreatedAtDesc(PropertyStatus status);
    List<Property> findAllByOrderByCreatedAtDesc();
    long countByStatus(PropertyStatus status);
    long countByListingType(ListingType listingType);
    long countByVerifiedTrue();
}
