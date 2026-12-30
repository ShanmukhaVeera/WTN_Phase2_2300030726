package com.estatehub.user.kafka;

import com.estatehub.user.dto.UserDtos.UserRegisteredEvent;
import com.estatehub.user.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class UserEventListener {

    private static final Logger log = LoggerFactory.getLogger(UserEventListener.class);

    private final UserService userService;
    private final ObjectMapper objectMapper;

    public UserEventListener(UserService userService, ObjectMapper objectMapper) {
        this.userService = userService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "${app.kafka.topics.user-registered:user.registered}", groupId = "user-service-group")
    public void onUserRegistered(String message) {
        try {
            UserRegisteredEvent event = objectMapper.readValue(message, UserRegisteredEvent.class);
            userService.createFromEvent(event);
        } catch (Exception ex) {
            log.error("Failed to process user.registered event: {}", message, ex);
        }
    }
}
