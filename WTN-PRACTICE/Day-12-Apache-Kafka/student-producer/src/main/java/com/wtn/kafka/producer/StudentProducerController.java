package com.wtn.kafka.producer;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/students")
public class StudentProducerController {
    private static final String TOPIC = "student-events";
    private final KafkaTemplate<String, StudentRegistrationEvent> kafkaTemplate;

    public StudentProducerController(KafkaTemplate<String, StudentRegistrationEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody StudentRegistrationEvent req) {
        StudentRegistrationEvent event = new StudentRegistrationEvent(
            req.studentId(), req.studentName(), req.department(), req.email(), Instant.now().toString()
        );
        kafkaTemplate.send(TOPIC, String.valueOf(event.studentId()), event);
        return Map.of("status", "EVENT_PUBLISHED", "topic", TOPIC, "event", event);
    }
}
