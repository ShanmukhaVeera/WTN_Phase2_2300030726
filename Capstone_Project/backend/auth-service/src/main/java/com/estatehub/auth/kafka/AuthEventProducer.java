package com.estatehub.auth.kafka;

import com.estatehub.auth.dto.AuthDtos.UserRegisteredEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class AuthEventProducer {

    private static final Logger log = LoggerFactory.getLogger(AuthEventProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String userRegisteredTopic;

    public AuthEventProducer(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper,
            @Value("${app.kafka.topics.user-registered:user.registered}") String userRegisteredTopic) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.userRegisteredTopic = userRegisteredTopic;
    }

    public void publishUserRegistered(UserRegisteredEvent event) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(userRegisteredTopic, String.valueOf(event.userId()), payload)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.warn("Failed to publish user.registered event for userId={}: {}", event.userId(), ex.getMessage());
                        } else {
                            log.info("Published user.registered event for userId={} to topic={}", event.userId(), userRegisteredTopic);
                        }
                    });
        } catch (JsonProcessingException ex) {
            log.error("Failed to serialize UserRegisteredEvent for userId={}", event.userId(), ex);
        } catch (Exception ex) {
            log.warn("Kafka unavailable while publishing user.registered for userId={}: {}", event.userId(), ex.getMessage());
        }
    }
}
