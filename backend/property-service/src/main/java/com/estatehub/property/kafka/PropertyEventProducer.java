package com.estatehub.property.kafka;

import com.estatehub.property.dto.PropertyDtos.PropertyEvent;
import com.estatehub.property.dto.PropertyDtos.TransactionEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class PropertyEventProducer {

    private static final Logger log = LoggerFactory.getLogger(PropertyEventProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String propertyTopic;
    private final String transactionTopic;

    public PropertyEventProducer(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper,
            @Value("${app.kafka.topics.property-events:property.events}") String propertyTopic,
            @Value("${app.kafka.topics.transaction-events:transaction.events}") String transactionTopic) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.propertyTopic = propertyTopic;
        this.transactionTopic = transactionTopic;
    }

    public void publishPropertyEvent(PropertyEvent event) {
        send(propertyTopic, String.valueOf(event.propertyId()), event);
    }

    public void publishTransactionEvent(TransactionEvent event) {
        send(transactionTopic, String.valueOf(event.transactionId()), event);
    }

    private void send(String topic, String key, Object event) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(topic, key, payload).whenComplete((res, ex) -> {
                if (ex != null) {
                    log.warn("Kafka publish failed topic={} key={}: {}", topic, key, ex.getMessage());
                } else {
                    log.info("Published Kafka event topic={} key={}", topic, key);
                }
            });
        } catch (Exception ex) {
            log.warn("Unable to publish Kafka event topic={} key={}: {}", topic, key, ex.getMessage());
        }
    }
}
