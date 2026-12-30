package com.estatehub.notification.kafka;

import com.estatehub.notification.service.NotificationService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class EstateHubEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(EstateHubEventConsumer.class);

    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    public EstateHubEventConsumer(NotificationService notificationService, ObjectMapper objectMapper) {
        this.notificationService = notificationService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "user.registered", groupId = "notification-service-group")
    public void onUserRegistered(String payload) {
        try {
            JsonNode n = objectMapper.readTree(payload);
            Long userId = n.path("userId").asLong();
            String name = n.path("fullName").asText("User");
            String role = n.path("role").asText("CUSTOMER");
            notificationService.create(
                    userId, "user.registered", "USER_REGISTERED",
                    "Welcome to EstateHub!",
                    "Hi " + name + ", your " + role + " account has been created successfully.",
                    userId
            );
        } catch (Exception ex) {
            log.error("Failed processing user.registered event", ex);
        }
    }

    @KafkaListener(topics = "property.events", groupId = "notification-service-group")
    public void onPropertyEvent(String payload) {
        try {
            JsonNode n = objectMapper.readTree(payload);
            String eventType = n.path("eventType").asText("PROPERTY_UPDATED");
            if ("PROPERTY_SYNC".equals(eventType)) return;
            Long propertyId = n.path("propertyId").asLong();
            Long agentId = n.path("agentId").asLong();
            String title = n.path("title").asText("Property");
            String status = n.path("status").asText("AVAILABLE");
            String city = n.path("city").asText("");
            notificationService.create(
                    agentId, "property.events", eventType,
                    "Property " + eventType.replace("PROPERTY_", "").replace("_", " "),
                    "Listing \"" + title + "\" (" + city + ") status is now " + status + ".",
                    propertyId
            );
        } catch (Exception ex) {
            log.error("Failed processing property.events event", ex);
        }
    }

    @KafkaListener(topics = "enquiry.events", groupId = "notification-service-group")
    public void onEnquiryEvent(String payload) {
        try {
            JsonNode n = objectMapper.readTree(payload);
            String eventType = n.path("eventType").asText("ENQUIRY_CREATED");
            Long enquiryId = n.path("enquiryId").asLong();
            Long agentId = n.path("agentId").asLong();
            Long customerId = n.path("customerId").asLong();
            String propertyTitle = n.path("propertyTitle").asText("Property");
            String customerName = n.path("customerName").asText("Customer");
            String agentName = n.path("agentName").asText("Agent");

            if ("ENQUIRY_CREATED".equals(eventType)) {
                notificationService.create(
                        agentId, "enquiry.events", eventType,
                        "New Property Enquiry",
                        customerName + " sent an enquiry for \"" + propertyTitle + "\".",
                        enquiryId
                );
            } else if ("ENQUIRY_RESPONDED".equals(eventType)) {
                notificationService.create(
                        customerId, "enquiry.events", eventType,
                        "Agent Responded to Your Enquiry",
                        agentName + " replied to your enquiry for \"" + propertyTitle + "\".",
                        enquiryId
                );
            } else {
                notificationService.create(
                        customerId, "enquiry.events", eventType,
                        "Enquiry Closed",
                        "Your enquiry for \"" + propertyTitle + "\" has been marked closed.",
                        enquiryId
                );
            }
        } catch (Exception ex) {
            log.error("Failed processing enquiry.events event", ex);
        }
    }

    @KafkaListener(topics = "visit.events", groupId = "notification-service-group")
    public void onVisitEvent(String payload) {
        try {
            JsonNode n = objectMapper.readTree(payload);
            String eventType = n.path("eventType").asText("VISIT_SCHEDULED");
            Long visitId = n.path("visitId").asLong();
            Long agentId = n.path("agentId").asLong();
            Long customerId = n.path("customerId").asLong();
            String propertyTitle = n.path("propertyTitle").asText("Property");
            String customerName = n.path("customerName").asText("Customer");
            String agentName = n.path("agentName").asText("Agent");
            String visitDate = n.path("visitDate").asText("");
            String timeSlot = n.path("timeSlot").asText("");
            String status = n.path("status").asText("");

            if ("VISIT_SCHEDULED".equals(eventType)) {
                notificationService.create(
                        agentId, "visit.events", eventType,
                        "New Site Visit Scheduled",
                        customerName + " requested a visit for \"" + propertyTitle + "\" on " + visitDate + " (" + timeSlot + ").",
                        visitId
                );
                notificationService.create(
                        customerId, "visit.events", eventType,
                        "Site Visit Request Sent",
                        "Your visit request for \"" + propertyTitle + "\" on " + visitDate + " (" + timeSlot + ") was sent to " + agentName + ".",
                        visitId
                );
            } else {
                notificationService.create(
                        customerId, "visit.events", eventType,
                        "Site Visit " + status,
                        "Your site visit for \"" + propertyTitle + "\" (" + visitDate + " " + timeSlot + ") is now " + status + ".",
                        visitId
                );
            }
        } catch (Exception ex) {
            log.error("Failed processing visit.events event", ex);
        }
    }

    @KafkaListener(topics = "transaction.events", groupId = "notification-service-group")
    public void onTransactionEvent(String payload) {
        try {
            JsonNode n = objectMapper.readTree(payload);
            String eventType = n.path("eventType").asText("TRANSACTION_CREATED");
            Long txId = n.path("transactionId").asLong();
            Long customerId = n.path("customerId").asLong();
            String ref = n.path("referenceNumber").asText("");
            String propertyTitle = n.path("propertyTitle").asText("Property");
            String txType = n.path("transactionType").asText("SALE");
            String status = n.path("status").asText("PENDING");
            String amount = n.path("agreedAmount").asText("0");

            notificationService.create(
                    customerId, "transaction.events", eventType,
                    txType + " Agreement " + status,
                    "Ref " + ref + " for \"" + propertyTitle + "\" (INR " + amount + ") is now " + status + ".",
                    txId
            );
        } catch (Exception ex) {
            log.error("Failed processing transaction.events event", ex);
        }
    }
}
