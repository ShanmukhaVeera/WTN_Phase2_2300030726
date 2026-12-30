package com.wtn.cb.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.*;

@Service
public class CourseIntegrationService {
    private final RestTemplate restTemplate = new RestTemplate();

    @CircuitBreaker(name = "courseServiceCB", fallbackMethod = "courseFallback")
    public Map<String, Object> fetchCourseDetails(Long courseId, boolean simulateDown) {
        if (simulateDown) {
            throw new RuntimeException("COURSE-SERVICE is unavailable (simulated outage)");
        }
        return Map.of("courseId", courseId, "title", "Spring Boot Microservices", "status", "LIVE");
    }

    public Map<String, Object> courseFallback(Long courseId, boolean simulateDown, Throwable ex) {
        return Map.of(
            "courseId", courseId,
            "title", "Fallback: Cached Course Overview",
            "status", "FALLBACK",
            "reason", ex.getMessage()
        );
    }
}
