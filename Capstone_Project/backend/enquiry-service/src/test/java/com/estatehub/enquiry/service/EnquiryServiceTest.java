package com.estatehub.enquiry.service;

import com.estatehub.enquiry.dto.EnquiryDtos.*;
import com.estatehub.enquiry.entity.PropertyEnquiry;
import com.estatehub.enquiry.entity.PropertyEnquiry.EnquiryStatus;
import com.estatehub.enquiry.exception.ApiException;
import com.estatehub.enquiry.repository.EnquiryRepository;
import com.estatehub.enquiry.security.JwtAuthenticationFilter.AuthenticatedUser;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnquiryServiceTest {

    @Mock private EnquiryRepository repository;
    @Mock private KafkaTemplate<String, String> kafkaTemplate;

    private EnquiryService enquiryService;

    @BeforeEach
    void setUp() {
        ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        enquiryService = new EnquiryService(repository, kafkaTemplate, mapper, "enquiry.events");
    }

    @Test
    void createEnquiry_savesOpenEnquiryAndPublishesKafka() {
        AuthenticatedUser customer = new AuthenticatedUser(4L, "arjun@estatehub.com", "Arjun Reddy", "CUSTOMER");
        when(repository.save(any(PropertyEnquiry.class))).thenAnswer(inv -> {
            PropertyEnquiry e = inv.getArgument(0);
            e.setId(7L);
            return e;
        });
        when(kafkaTemplate.send(anyString(), anyString(), anyString()))
                .thenReturn(CompletableFuture.completedFuture(null));

        CreateEnquiryRequest req = new CreateEnquiryRequest(
                1L, "Modern 2BHK Apartment", "Vijayawada", 2L, "Ravi Kumar",
                "+91-9701122334", "Is the price negotiable?"
        );
        EnquiryResponse res = enquiryService.create(req, customer);

        assertEquals(7L, res.id());
        assertEquals(EnquiryStatus.OPEN, res.status());
        assertEquals("Arjun Reddy", res.customerName());
        verify(kafkaTemplate, times(1)).send(eq("enquiry.events"), eq("7"), anyString());
    }

    @Test
    void respond_byOtherAgent_throwsForbidden() {
        PropertyEnquiry existing = new PropertyEnquiry();
        existing.setId(7L);
        existing.setAgentId(2L);
        when(repository.findById(7L)).thenReturn(Optional.of(existing));

        AuthenticatedUser otherAgent = new AuthenticatedUser(3L, "priya@estatehub.com", "Priya", "AGENT");
        ApiException ex = assertThrows(ApiException.class,
                () -> enquiryService.respond(7L, new RespondEnquiryRequest("Hello", EnquiryStatus.RESPONDED), otherAgent));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
    }

    @Test
    void respond_byAssignedAgent_updatesStatus() {
        PropertyEnquiry existing = new PropertyEnquiry();
        existing.setId(7L);
        existing.setAgentId(2L);
        existing.setCustomerId(4L);
        existing.setPropertyId(1L);
        existing.setPropertyTitle("2BHK");
        existing.setStatus(EnquiryStatus.OPEN);

        when(repository.findById(7L)).thenReturn(Optional.of(existing));
        when(repository.save(any(PropertyEnquiry.class))).thenAnswer(inv -> inv.getArgument(0));
        when(kafkaTemplate.send(anyString(), anyString(), anyString()))
                .thenReturn(CompletableFuture.completedFuture(null));

        AuthenticatedUser agent = new AuthenticatedUser(2L, "ravi@estatehub.com", "Ravi Kumar", "AGENT");
        EnquiryResponse res = enquiryService.respond(
                7L, new RespondEnquiryRequest("Yes, slightly negotiable!", EnquiryStatus.RESPONDED), agent);

        assertEquals(EnquiryStatus.RESPONDED, res.status());
        assertEquals("Yes, slightly negotiable!", res.agentResponse());
    }

    @Test
    void getStats_returnsCounts() {
        when(repository.count()).thenReturn(5L);
        when(repository.countByStatus(EnquiryStatus.OPEN)).thenReturn(2L);
        when(repository.countByStatus(EnquiryStatus.RESPONDED)).thenReturn(2L);
        when(repository.countByStatus(EnquiryStatus.CLOSED)).thenReturn(1L);

        EnquiryStatsResponse stats = enquiryService.getStats();

        assertEquals(5L, stats.totalEnquiries());
        assertEquals(2L, stats.openEnquiries());
    }
}
