package com.estatehub.search.service;

import com.estatehub.search.dto.SearchDtos.*;
import com.estatehub.search.entity.PropertySearchDocument;
import com.estatehub.search.repository.PropertySearchRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SearchServiceTest {

    @Mock private PropertySearchRepository repository;
    private SearchService searchService;

    @BeforeEach
    void setUp() {
        searchService = new SearchService(repository, "http://localhost:8083");
    }

    @Test
    void handlePropertyEvent_created_upsertsDocument() {
        PropertyEvent event = new PropertyEvent(
                "PROPERTY_CREATED", 1L, "2BHK Apartment in Vijayawada", "Desc",
                "APARTMENT", "SALE", "AVAILABLE", new BigDecimal("5800000"), 1220, 2, 2,
                "SEMI_FURNISHED", "Lift,Parking", "Benz Circle", "Benz Circle",
                "Vijayawada", "Andhra Pradesh", "520010", 16.4971, 80.6532, "Near Mall",
                2L, "Ravi", "ravi@estatehub.com", "+91-9848012345", true, true,
                "https://example.com/img.jpg", Instant.now()
        );

        searchService.handlePropertyEvent(event);

        verify(repository, times(1)).save(argThat(doc ->
                doc.getPropertyId().equals(1L) && "Vijayawada".equals(doc.getCity())));
    }

    @Test
    void handlePropertyEvent_deleted_removesDocument() {
        PropertyEvent event = new PropertyEvent(
                "PROPERTY_DELETED", 42L, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null, null, null, null, null, null,
                false, false, null, Instant.now()
        );

        searchService.handlePropertyEvent(event);

        verify(repository, times(1)).deleteById(42L);
    }

    @Test
    void search_returnsPagedResults() {
        PropertySearchDocument doc = new PropertySearchDocument();
        doc.setPropertyId(1L);
        doc.setTitle("Modern 2BHK Apartment");
        doc.setCity("Vijayawada");
        doc.setPrice(new BigDecimal("5800000"));
        doc.setBedrooms(2);

        when(repository.count()).thenReturn(1L);
        when(repository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(doc)));

        SearchResponse res = searchService.search(
                "2BHK", "Vijayawada", null, "APARTMENT", "SALE", "AVAILABLE",
                2, null, null, null, null, "newest", 0, 12
        );

        assertEquals(1, res.totalElements());
        assertEquals("Modern 2BHK Apartment", res.content().get(0).title());
    }

    @Test
    void getCities_mapsCityCounts() {
        when(repository.count()).thenReturn(2L);
        when(repository.countAvailableByCity()).thenReturn(List.of(
                new Object[]{"Vijayawada", 4L},
                new Object[]{"Hyderabad", 2L}
        ));

        List<CityCount> cities = searchService.getCities();

        assertEquals(2, cities.size());
        assertEquals("Vijayawada", cities.get(0).city());
        assertEquals(4L, cities.get(0).count());
    }
}
