package com.estatehub.visit.service;

import com.estatehub.visit.dto.VisitDtos.*;
import com.estatehub.visit.entity.SiteVisit;
import com.estatehub.visit.entity.SiteVisit.VisitStatus;
import com.estatehub.visit.exception.ApiException;
import com.estatehub.visit.repository.SiteVisitRepository;
import com.estatehub.visit.security.JwtAuthenticationFilter.AuthenticatedUser;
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
public class VisitService {

    private static final Logger log = LoggerFactory.getLogger(VisitService.class);

    private final SiteVisitRepository repository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String visitTopic;

    public VisitService(
            SiteVisitRepository repository,
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper,
            @Value("${app.kafka.topics.visit-events:visit.events}") String visitTopic) {
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.visitTopic = visitTopic;
    }

    @Transactional
    public VisitResponse schedule(ScheduleVisitRequest req, AuthenticatedUser customer) {
        boolean slotTaken = repository.existsByPropertyIdAndVisitDateAndTimeSlotAndStatusIn(
                req.propertyId(),
                req.visitDate(),
                req.timeSlot().trim(),
                List.of(VisitStatus.PENDING, VisitStatus.CONFIRMED, VisitStatus.RESCHEDULED)
        );
        if (slotTaken) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "This site visit time slot is already booked. Please choose another slot.");
        }

        SiteVisit visit = new SiteVisit();
        visit.setPropertyId(req.propertyId());
        visit.setPropertyTitle(req.propertyTitle().trim());
        visit.setPropertyLocality(req.propertyLocality());
        visit.setPropertyCity(req.propertyCity());
        visit.setAgentId(req.agentId());
        visit.setAgentName(req.agentName().trim());
        visit.setAgentEmail(req.agentEmail());
        visit.setCustomerId(customer.userId());
        visit.setCustomerName(customer.fullName());
        visit.setCustomerEmail(customer.email());
        visit.setCustomerPhone(req.customerPhone());
        visit.setVisitDate(req.visitDate());
        visit.setTimeSlot(req.timeSlot().trim());
        visit.setNotes(req.notes());
        visit.setStatus(VisitStatus.PENDING);

        SiteVisit saved = repository.save(visit);
        log.info("Scheduled site visit id={} propertyId={} date={} slot={}", saved.getId(), saved.getPropertyId(), saved.getVisitDate(), saved.getTimeSlot());
        publishEvent("VISIT_SCHEDULED", saved);
        return toResponse(saved);
    }

    @Transactional
    public VisitResponse updateStatus(Long id, UpdateVisitStatusRequest req, AuthenticatedUser user) {
        SiteVisit visit = repository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Site visit not found"));

        boolean isAdmin = "ADMIN".equalsIgnoreCase(user.role());
        boolean isAgent = visit.getAgentId().equals(user.userId());
        boolean isCustomer = visit.getCustomerId().equals(user.userId());

        if (req.status() == VisitStatus.CANCELLED) {
            if (!isAdmin && !isAgent && !isCustomer) {
                throw new ApiException(HttpStatus.FORBIDDEN, "Not allowed to cancel this visit");
            }
        } else if (!isAdmin && !isAgent) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only the assigned agent or admin can update visit status");
        }

        visit.setStatus(req.status());
        if (req.status() == VisitStatus.RESCHEDULED) {
            if (req.rescheduledDate() != null) visit.setVisitDate(req.rescheduledDate());
            if (req.rescheduledSlot() != null && !req.rescheduledSlot().isBlank()) {
                visit.setTimeSlot(req.rescheduledSlot().trim());
            }
        }
        if (req.agentRemarks() != null) {
            visit.setAgentRemarks(req.agentRemarks().trim());
        }

        SiteVisit saved = repository.save(visit);
        publishEvent("VISIT_" + saved.getStatus().name(), saved);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<VisitResponse> listMine(AuthenticatedUser user) {
        List<SiteVisit> list;
        if ("ADMIN".equalsIgnoreCase(user.role())) {
            list = repository.findAllByOrderByVisitDateDescCreatedAtDesc();
        } else if ("AGENT".equalsIgnoreCase(user.role())) {
            list = repository.findByAgentIdOrderByVisitDateDescCreatedAtDesc(user.userId());
        } else {
            list = repository.findByCustomerIdOrderByVisitDateDescCreatedAtDesc(user.userId());
        }
        return list.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<VisitResponse> listAll() {
        return repository.findAllByOrderByVisitDateDescCreatedAtDesc().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public VisitStatsResponse getStats() {
        return new VisitStatsResponse(
                repository.count(),
                repository.countByStatus(VisitStatus.PENDING),
                repository.countByStatus(VisitStatus.CONFIRMED),
                repository.countByStatus(VisitStatus.COMPLETED),
                repository.countByStatus(VisitStatus.CANCELLED)
        );
    }

    private void publishEvent(String eventType, SiteVisit v) {
        try {
            VisitEvent event = new VisitEvent(
                    eventType, v.getId(), v.getPropertyId(), v.getPropertyTitle(), v.getPropertyCity(),
                    v.getAgentId(), v.getAgentName(), v.getCustomerId(), v.getCustomerName(),
                    v.getVisitDate(), v.getTimeSlot(), v.getStatus().name(), v.getAgentRemarks(), Instant.now()
            );
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(visitTopic, String.valueOf(v.getId()), payload)
                    .whenComplete((res, ex) -> {
                        if (ex != null) {
                            log.warn("Kafka publish failed topic={}: {}", visitTopic, ex.getMessage());
                        }
                    });
        } catch (Exception ex) {
            log.warn("Unable to publish visit event: {}", ex.getMessage());
        }
    }

    private VisitResponse toResponse(SiteVisit v) {
        return new VisitResponse(
                v.getId(), v.getPropertyId(), v.getPropertyTitle(), v.getPropertyLocality(),
                v.getPropertyCity(), v.getAgentId(), v.getAgentName(), v.getAgentEmail(),
                v.getCustomerId(), v.getCustomerName(), v.getCustomerEmail(), v.getCustomerPhone(),
                v.getVisitDate(), v.getTimeSlot(), v.getNotes(), v.getAgentRemarks(),
                v.getStatus(), v.getCreatedAt(), v.getUpdatedAt()
        );
    }
}
