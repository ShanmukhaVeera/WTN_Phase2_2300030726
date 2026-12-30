package com.estatehub.property.service;

import com.estatehub.property.dto.PropertyDtos.*;
import com.estatehub.property.entity.Property;
import com.estatehub.property.entity.Property.ListingType;
import com.estatehub.property.entity.Property.PropertyStatus;
import com.estatehub.property.entity.Property.PropertyType;
import com.estatehub.property.exception.ApiException;
import com.estatehub.property.kafka.PropertyEventProducer;
import com.estatehub.property.repository.PropertyImageRepository;
import com.estatehub.property.repository.PropertyRepository;
import com.estatehub.property.repository.PropertyTransactionRepository;
import com.estatehub.property.security.JwtAuthenticationFilter.AuthenticatedUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PropertyServiceTest {

    @Mock private PropertyRepository propertyRepository;
    @Mock private PropertyImageRepository imageRepository;
    @Mock private PropertyTransactionRepository transactionRepository;
    @Mock private PropertyEventProducer eventProducer;

    @TempDir Path tempDir;

    private PropertyService propertyService;

    @BeforeEach
    void setUp() {
        propertyService = new PropertyService(
                propertyRepository, imageRepository, transactionRepository, eventProducer, tempDir.toString()
        );
    }

    private PropertyRequest sampleRequest() {
        return new PropertyRequest(
                "Modern 2BHK Apartment", "Well-ventilated gated community apartment in Vijayawada",
                PropertyType.APARTMENT, ListingType.SALE, new BigDecimal("5800000"),
                1220, 2, 2, 4, 8, "SEMI_FURNISHED", "East", 1, "Lift,Parking,Power Backup",
                "Plot 18, Benz Circle", "Benz Circle", "Vijayawada", "Andhra Pradesh", "520010",
                16.4971, 80.6532, "Near Trendset Mall", "+91-9848012345",
                "https://example.com/apartment.jpg"
        );
    }

    @Test
    void createProperty_publishesPropertyCreatedEvent() {
        AuthenticatedUser agent = new AuthenticatedUser(2L, "ravi@estatehub.com", "Ravi Kumar", "AGENT");
        when(propertyRepository.save(any(Property.class))).thenAnswer(inv -> {
            Property p = inv.getArgument(0);
            p.setId(101L);
            return p;
        });

        PropertyResponse res = propertyService.create(sampleRequest(), agent);

        assertEquals(101L, res.id());
        assertEquals("Vijayawada", res.city());
        assertEquals(PropertyStatus.AVAILABLE, res.status());
        assertEquals("https://example.com/apartment.jpg", res.coverImageUrl());
        assertFalse(res.verified());
        verify(eventProducer, times(1)).publishPropertyEvent(argThat(e ->
                "PROPERTY_CREATED".equals(e.eventType()) && e.propertyId().equals(101L)));
    }

    @Test
    void updateProperty_byNonOwner_throwsForbidden() {
        Property existing = new Property();
        existing.setId(101L);
        existing.setAgentId(2L);
        when(propertyRepository.findById(101L)).thenReturn(Optional.of(existing));

        AuthenticatedUser otherAgent = new AuthenticatedUser(3L, "priya@estatehub.com", "Priya", "AGENT");
        ApiException ex = assertThrows(ApiException.class,
                () -> propertyService.update(101L, sampleRequest(), otherAgent));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
        verify(propertyRepository, never()).save(any());
    }

    @Test
    void deleteProperty_byOwner_deletesAndPublishesDeletedEvent() {
        Property existing = new Property();
        existing.setId(55L);
        existing.setAgentId(2L);
        existing.setPropertyType(PropertyType.APARTMENT);
        existing.setListingType(ListingType.SALE);
        existing.setStatus(PropertyStatus.AVAILABLE);
        when(propertyRepository.findById(55L)).thenReturn(Optional.of(existing));

        AuthenticatedUser owner = new AuthenticatedUser(2L, "ravi@estatehub.com", "Ravi", "AGENT");
        propertyService.delete(55L, owner);

        verify(propertyRepository).delete(existing);
        verify(eventProducer).publishPropertyEvent(argThat(e -> "PROPERTY_DELETED".equals(e.eventType())));
    }

    @Test
    void uploadImages_unsupportedExtension_throwsBadRequest() {
        Property existing = new Property();
        existing.setId(55L);
        existing.setAgentId(2L);
        when(propertyRepository.findById(55L)).thenReturn(Optional.of(existing));

        AuthenticatedUser owner = new AuthenticatedUser(2L, "ravi@estatehub.com", "Ravi", "AGENT");
        MockMultipartFile exeFile = new MockMultipartFile("files", "virus.exe", "application/octet-stream", "abc".getBytes());

        ApiException ex = assertThrows(ApiException.class,
                () -> propertyService.uploadImages(55L, new MultipartFile[]{exeFile}, owner));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }
}
