package com.estatehub.enquiry.service;

import com.estatehub.enquiry.dto.EnquiryDtos.*;
import com.estatehub.enquiry.entity.PropertyEnquiry;
import com.estatehub.enquiry.entity.PropertyEnquiry.EnquiryStatus;
import com.estatehub.enquiry.exception.ApiException;
import com.estatehub.enquiry.repository.EnquiryRepository;
import com.estatehub.enquiry.security.JwtAuthenticationFilter.AuthenticatedUser;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class EnquiryService {

    private static final Logger log = LoggerFactory.getLogger(EnquiryService.class);

    private final EnquiryRepository repository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String enquiryTopic;

    public EnquiryService(
            EnquiryRepository repository,
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper,
            @Value("${app.kafka.topics.enquiry-events:enquiry.events}") String enquiryTopic) {
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.enquiryTopic = enquiryTopic;
    }

    @Transactional
    public EnquiryResponse create(CreateEnquiryRequest req, AuthenticatedUser customer) {
        PropertyEnquiry e = new PropertyEnquiry();
        e.setPropertyId(req.propertyId());
        e.setPropertyTitle(req.propertyTitle().trim());
        e.setPropertyCity(req.propertyCity());
        e.setAgentId(req.agentId());
        e.setAgentName(req.agentName().trim());
        e.setCustomerId(customer.userId());
        e.setCustomerName(customer.fullName());
        e.setCustomerEmail(customer.email());
        e.setCustomerPhone(req.customerPhone());
        e.setMessage(req.message().trim());
        e.setStatus(EnquiryStatus.OPEN);

        PropertyEnquiry saved = repository.save(e);
        publishEvent("ENQUIRY_CREATED", saved);
        return toResponse(saved);
    }

    @Transactional
    public EnquiryResponse respond(Long id, RespondEnquiryRequest req, AuthenticatedUser currentUser) {
        PropertyEnquiry e = repository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Enquiry not found"));
        boolean isAdmin = "ADMIN".equalsIgnoreCase(currentUser.role());
        if (!isAdmin && !e.getAgentId().equals(currentUser.userId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only the assigned agent or admin can respond");
        }
        e.setAgentResponse(req.agentResponse().trim());
        e.setStatus(req.status() != null ? req.status() : EnquiryStatus.RESPONDED);
        PropertyEnquiry saved = repository.save(e);
        publishEvent("ENQUIRY_RESPONDED", saved);
        return toResponse(saved);
    }

    @Transactional
    public EnquiryResponse close(Long id, AuthenticatedUser currentUser) {
        PropertyEnquiry e = repository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Enquiry not found"));
        boolean isAdmin = "ADMIN".equalsIgnoreCase(currentUser.role());
        boolean isParticipant = e.getAgentId().equals(currentUser.userId()) || e.getCustomerId().equals(currentUser.userId());
        if (!isAdmin && !isParticipant) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Access denied");
        }
        e.setStatus(EnquiryStatus.CLOSED);
        PropertyEnquiry saved = repository.save(e);
        publishEvent("ENQUIRY_CLOSED", saved);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<EnquiryResponse> listMine(AuthenticatedUser user) {
        List<PropertyEnquiry> list;
        if ("ADMIN".equalsIgnoreCase(user.role())) {
            list = repository.findAllByOrderByCreatedAtDesc();
        } else if ("AGENT".equalsIgnoreCase(user.role())) {
            list = repository.findByAgentIdOrderByCreatedAtDesc(user.userId());
        } else {
            list = repository.findByCustomerIdOrderByCreatedAtDesc(user.userId());
        }
        return list.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<EnquiryResponse> listAll() {
        return repository.findAllByOrderByCreatedAtDesc().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public EnquiryStatsResponse getStats() {
        return new EnquiryStatsResponse(
                repository.count(),
                repository.countByStatus(EnquiryStatus.OPEN),
                repository.countByStatus(EnquiryStatus.RESPONDED),
                repository.countByStatus(EnquiryStatus.CLOSED)
        );
    }

    private void publishEvent(String eventType, PropertyEnquiry e) {
        try {
            EnquiryEvent event = new EnquiryEvent(
                    eventType, e.getId(), e.getPropertyId(), e.getPropertyTitle(),
                    e.getAgentId(), e.getAgentName(), e.getCustomerId(), e.getCustomerName(),
                    e.getStatus().name(), e.getMessage(), e.getAgentResponse(), Instant.now()
            );
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(enquiryTopic, String.valueOf(e.getId()), payload)
                    .whenComplete((res, ex) -> {
                        if (ex != null) {
                            log.warn("Kafka publish failed topic={}: {}", enquiryTopic, ex.getMessage());
                        }
                    });
        } catch (Exception ex) {
            log.warn("Unable to publish enquiry event: {}", ex.getMessage());
        }
    }

    private EnquiryResponse toResponse(PropertyEnquiry e) {
        return new EnquiryResponse(
                e.getId(), e.getPropertyId(), e.getPropertyTitle(), e.getPropertyCity(),
                e.getAgentId(), e.getAgentName(), e.getCustomerId(), e.getCustomerName(),
                e.getCustomerEmail(), e.getCustomerPhone(), e.getMessage(), e.getAgentResponse(),
                e.getStatus(), e.getCreatedAt(), e.getUpdatedAt()
        );
    }
}
