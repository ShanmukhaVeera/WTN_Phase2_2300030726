package com.estatehub.search.kafka;

import com.estatehub.search.dto.SearchDtos.PropertyEvent;
import com.estatehub.search.service.SearchService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PropertySearchEventListener {

    private static final Logger log = LoggerFactory.getLogger(PropertySearchEventListener.class);

    private final SearchService searchService;
    private final ObjectMapper objectMapper;

    public PropertySearchEventListener(SearchService searchService, ObjectMapper objectMapper) {
        this.searchService = searchService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "${app.kafka.topics.property-events:property.events}", groupId = "search-service-group")
    public void onPropertyEvent(String message) {
        try {
            PropertyEvent event = objectMapper.readValue(message, PropertyEvent.class);
            searchService.handlePropertyEvent(event);
        } catch (Exception ex) {
            log.error("Failed to process property.events message in SearchService", ex);
        }
    }
}
