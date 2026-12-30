package com.wtn.capstone.marks;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import java.util.Map;

@Service
public class MarksNotificationConsumer {
    private static final Logger log = LoggerFactory.getLogger(MarksNotificationConsumer.class);

    @KafkaListener(topics = "student-events", groupId = "capstone-marks-group")
    public void onStudentRegistered(Map<String, Object> event) {
        log.info("[NOTIFICATION] Welcome email queued for {}", event.get("email"));
        log.info("[MARKS-DB] Initialized transcript for student {}", event.get("studentName"));
    }
}
