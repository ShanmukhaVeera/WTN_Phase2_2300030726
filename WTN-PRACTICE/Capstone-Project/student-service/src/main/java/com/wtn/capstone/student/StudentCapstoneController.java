package com.wtn.capstone.student;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/students")
public class StudentCapstoneController {
    private final KafkaTemplate<String, Map<String, Object>> kafka;
    public StudentCapstoneController(KafkaTemplate<String, Map<String, Object>> kafka) { this.kafka = kafka; }

    @PostMapping("/register")
    @CircuitBreaker(name = "courseServiceCB", fallbackMethod = "registerFallback")
    public Map<String, Object> register(@RequestBody Map<String, Object> student) {
        kafka.send("student-events", student);
        return Map.of("status", "REGISTERED", "eventPublished", "student-events", "student", student);
    }

    public Map<String, Object> registerFallback(Map<String, Object> student, Throwable ex) {
        return Map.of("status", "QUEUED_FALLBACK", "reason", ex.getMessage());
    }
}
