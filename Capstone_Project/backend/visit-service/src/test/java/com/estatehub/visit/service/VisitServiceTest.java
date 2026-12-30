package com.estatehub.visit.service;

import com.estatehub.visit.dto.VisitDtos.*;
import com.estatehub.visit.entity.SiteVisit;
import com.estatehub.visit.entity.SiteVisit.VisitStatus;
import com.estatehub.visit.exception.ApiException;
import com.estatehub.visit.repository.SiteVisitRepository;
import com.estatehub.visit.security.JwtAuthenticationFilter.AuthenticatedUser;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.LocalDate;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VisitServiceTest {

    @Mock private SiteVisitRepository repository;
    @Mock private KafkaTemplate<String, String> kafkaTemplate;

    private VisitService visitService;

    @BeforeEach
    void setUp() {
        ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        visitService = new VisitService(repository, kafkaTemplate, mapper, "visit.events");
    }

    private ScheduleVisitRequest sampleRequest() {
        return new ScheduleVisitRequest(
                1L, "Modern 2BHK Apartment", "Benz Circle", "Vijayawada",
                2L, "Ravi Kumar", "ravi@estatehub.com", "+91-9701122334",
                LocalDate.now().plusDays(2), "10:00 AM - 11:00 AM", "Interested in east-facing unit"
        );
    }

    @Test
    void schedule_slotAvailable_createsPendingVisitAndPublishesEvent() {
        AuthenticatedUser customer = new AuthenticatedUser(4L, "arjun@estatehub.com", "Arjun Reddy", "CUSTOMER");
        when(repository.existsByPropertyIdAndVisitDateAndTimeSlotAndStatusIn(any(), any(), any(), any()))
                .thenReturn(false);
        when(repository.save(any(SiteVisit.class))).thenAnswer(inv -> {
            SiteVisit v = inv.getArgument(0);
            v.setId(21L);
            return v;
        });
        when(kafkaTemplate.send(anyString(), anyString(), anyString()))
                .thenReturn(CompletableFuture.completedFuture(null));

        VisitResponse res = visitService.schedule(sampleRequest(), customer);

        assertEquals(21L, res.id());
        assertEquals(VisitStatus.PENDING, res.status());
        assertEquals("Vijayawada", res.propertyCity());
        verify(kafkaTemplate).send(eq("visit.events"), eq("21"), anyString());
    }

    @Test
    void schedule_slotAlreadyBooked_throwsConflict() {
        AuthenticatedUser customer = new AuthenticatedUser(4L, "arjun@estatehub.com", "Arjun Reddy", "CUSTOMER");
        when(repository.existsByPropertyIdAndVisitDateAndTimeSlotAndStatusIn(any(), any(), any(), any()))
                .thenReturn(true);

        ApiException ex = assertThrows(ApiException.class,
                () -> visitService.schedule(sampleRequest(), customer));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(repository, never()).save(any());
    }

    @Test
    void updateStatus_confirmByCustomer_throwsForbidden() {
        SiteVisit existing = new SiteVisit();
        existing.setId(21L);
        existing.setAgentId(2L);
        existing.setCustomerId(4L);
        when(repository.findById(21L)).thenReturn(Optional.of(existing));

        AuthenticatedUser customer = new AuthenticatedUser(4L, "arjun@estatehub.com", "Arjun Reddy", "CUSTOMER");
        ApiException ex = assertThrows(ApiException.class,
                () -> visitService.updateStatus(21L,
                        new UpdateVisitStatusRequest(VisitStatus.CONFIRMED, null, null, null), customer));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
    }

    @Test
    void updateStatus_cancelByCustomer_succeeds() {
        SiteVisit existing = new SiteVisit();
        existing.setId(21L);
        existing.setAgentId(2L);
        existing.setCustomerId(4L);
        existing.setPropertyId(1L);
        existing.setVisitDate(LocalDate.now().plusDays(2));
        existing.setTimeSlot("10:00 AM - 11:00 AM");
        existing.setStatus(VisitStatus.PENDING);

        when(repository.findById(21L)).thenReturn(Optional.of(existing));
        when(repository.save(any(SiteVisit.class))).thenAnswer(inv -> inv.getArgument(0));
        when(kafkaTemplate.send(anyString(), anyString(), anyString()))
                .thenReturn(CompletableFuture.completedFuture(null));

        AuthenticatedUser customer = new AuthenticatedUser(4L, "arjun@estatehub.com", "Arjun Reddy", "CUSTOMER");
        VisitResponse res = visitService.updateStatus(21L,
                new UpdateVisitStatusRequest(VisitStatus.CANCELLED, null, null, "Need to reschedule"), customer);

        assertEquals(VisitStatus.CANCELLED, res.status());
    }
}
