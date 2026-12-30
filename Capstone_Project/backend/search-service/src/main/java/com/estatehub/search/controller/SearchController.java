package com.estatehub.search.controller;

import com.estatehub.search.dto.SearchDtos.CityCount;
import com.estatehub.search.dto.SearchDtos.SearchResponse;
import com.estatehub.search.service.SearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/search")
@Tag(name = "Property Search", description = "Advanced Search, Filtering & Location Discovery")
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping
    @Operation(summary = "Search and filter properties by keyword, city, type, BHK, price range, and more")
    public ResponseEntity<SearchResponse> search(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "city", required = false) String city,
            @RequestParam(value = "locality", required = false) String locality,
            @RequestParam(value = "propertyType", required = false) String propertyType,
            @RequestParam(value = "listingType", required = false) String listingType,
            @RequestParam(value = "status", required = false, defaultValue = "AVAILABLE") String status,
            @RequestParam(value = "bedrooms", required = false) Integer bedrooms,
            @RequestParam(value = "minPrice", required = false) BigDecimal minPrice,
            @RequestParam(value = "maxPrice", required = false) BigDecimal maxPrice,
            @RequestParam(value = "furnishing", required = false) String furnishing,
            @RequestParam(value = "featured", required = false) Boolean featured,
            @RequestParam(value = "sortBy", required = false, defaultValue = "newest") String sortBy,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "12") int size) {
        return ResponseEntity.ok(searchService.search(
                keyword, city, locality, propertyType, listingType, status,
                bedrooms, minPrice, maxPrice, furnishing, featured, sortBy, page, size));
    }

    @GetMapping("/cities")
    @Operation(summary = "Get available cities and listing counts")
    public ResponseEntity<List<CityCount>> cities() {
        return ResponseEntity.ok(searchService.getCities());
    }

    @PostMapping("/sync")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin: Trigger immediate sync from PropertyService")
    public ResponseEntity<Map<String, Object>> sync() {
        int count = searchService.syncFromPropertyService();
        return ResponseEntity.ok(Map.of("synced", count));
    }
}
