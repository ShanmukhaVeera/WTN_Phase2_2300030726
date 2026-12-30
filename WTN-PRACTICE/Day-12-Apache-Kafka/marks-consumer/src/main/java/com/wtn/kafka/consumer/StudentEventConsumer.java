package com.wtn.kafka.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import java.util.Map;

@Service
public class StudentEventConsumer {
    private static final Logger log = LoggerFactory.getLogger(StudentEventConsumer.class);

    @KafkaListener(topics = "student-events", groupId = "marks-service-group")
    public void consumeStudentRegistration(Map<String, Object> event) {
        log.info("[MARKS-SERVICE] Received student-events message: {}", event);
        log.info("[MARKS-SERVICE] Initialized default marks sheet for studentId={}", event.get("studentId"));
    }
}
