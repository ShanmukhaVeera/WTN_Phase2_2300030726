package com.estatehub.property.service;

import com.estatehub.property.dto.PropertyDtos.*;
import com.estatehub.property.entity.Property;
import com.estatehub.property.entity.Property.PropertyStatus;
import com.estatehub.property.entity.PropertyTransaction;
import com.estatehub.property.entity.PropertyTransaction.TransactionStatus;
import com.estatehub.property.entity.PropertyTransaction.TransactionType;
import com.estatehub.property.exception.ApiException;
import com.estatehub.property.kafka.PropertyEventProducer;
import com.estatehub.property.repository.PropertyTransactionRepository;
import com.estatehub.property.security.JwtAuthenticationFilter.AuthenticatedUser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock private PropertyTransactionRepository transactionRepository;
    @Mock private PropertyService propertyService;
    @Mock private PropertyEventProducer eventProducer;

    @InjectMocks private TransactionService transactionService;

    @Test
    void createTransaction_marksPropertyUnderOfferAndPublishesEvent() {
        Property prop = new Property();
        prop.setId(1L);
        prop.setTitle("2BHK Vijayawada");
        prop.setAgentId(2L);
        prop.setAgentName("Ravi Kumar");

        AuthenticatedUser agent = new AuthenticatedUser(2L, "ravi@estatehub.com", "Ravi Kumar", "AGENT");
        when(propertyService.findEntity(1L)).thenReturn(prop);
        when(transactionRepository.save(any(PropertyTransaction.class))).thenAnswer(inv -> {
            PropertyTransaction tx = inv.getArgument(0);
            tx.setId(9L);
            return tx;
        });

        CreateTransactionRequest req = new CreateTransactionRequest(
                1L, 4L, "Arjun Reddy", "arjun@estatehub.com", TransactionType.SALE,
                new BigDecimal("5700000"), null, LocalDate.now(), null, "Agreed after visit"
        );
        TransactionResponse res = transactionService.create(req, agent);

        assertTrue(res.referenceNumber().startsWith("EH-SALE-"));
        assertEquals(TransactionStatus.PENDING, res.status());
        verify(propertyService).markPropertyStatusInternal(prop, PropertyStatus.UNDER_OFFER);
        verify(eventProducer).publishTransactionEvent(argThat(e -> "TRANSACTION_CREATED".equals(e.eventType())));
    }

    @Test
    void updateStatus_completedRent_marksPropertyRented() {
        Property prop = new Property();
        prop.setId(2L);

        PropertyTransaction tx = new PropertyTransaction();
        tx.setId(11L);
        tx.setPropertyId(2L);
        tx.setPropertyTitle("2BHK Patamata");
        tx.setAgentId(2L);
        tx.setTransactionType(TransactionType.RENT);
        tx.setStatus(TransactionStatus.PENDING);

        AuthenticatedUser agent = new AuthenticatedUser(2L, "ravi@estatehub.com", "Ravi Kumar", "AGENT");
        when(transactionRepository.findById(11L)).thenReturn(Optional.of(tx));
        when(propertyService.findEntity(2L)).thenReturn(prop);
        when(transactionRepository.save(any(PropertyTransaction.class))).thenAnswer(inv -> inv.getArgument(0));

        TransactionResponse res = transactionService.updateStatus(
                11L, new UpdateTransactionStatusRequest(TransactionStatus.COMPLETED, "Lease signed"), agent);

        assertEquals(TransactionStatus.COMPLETED, res.status());
        verify(propertyService).markPropertyStatusInternal(prop, PropertyStatus.RENTED);
    }

    @Test
    void updateStatus_cancelled_restoresPropertyAvailable() {
        Property prop = new Property();
        prop.setId(2L);

        PropertyTransaction tx = new PropertyTransaction();
        tx.setId(12L);
        tx.setPropertyId(2L);
        tx.setAgentId(2L);
        tx.setTransactionType(TransactionType.SALE);
        tx.setStatus(TransactionStatus.PENDING);

        AuthenticatedUser admin = new AuthenticatedUser(1L, "admin@estatehub.com", "Admin", "ADMIN");
        when(transactionRepository.findById(12L)).thenReturn(Optional.of(tx));
        when(propertyService.findEntity(2L)).thenReturn(prop);
        when(transactionRepository.save(any(PropertyTransaction.class))).thenAnswer(inv -> inv.getArgument(0));

        transactionService.updateStatus(
                12L, new UpdateTransactionStatusRequest(TransactionStatus.CANCELLED, "Buyer backed out"), admin);

        verify(propertyService).markPropertyStatusInternal(prop, PropertyStatus.AVAILABLE);
    }

    @Test
    void createTransaction_byWrongAgent_throwsForbidden() {
        Property prop = new Property();
        prop.setId(1L);
        prop.setAgentId(2L);
        when(propertyService.findEntity(1L)).thenReturn(prop);

        AuthenticatedUser otherAgent = new AuthenticatedUser(3L, "priya@estatehub.com", "Priya", "AGENT");
        CreateTransactionRequest req = new CreateTransactionRequest(
                1L, 4L, "Arjun", "arjun@estatehub.com", TransactionType.SALE,
                new BigDecimal("5700000"), null, LocalDate.now(), null, null
        );
        ApiException ex = assertThrows(ApiException.class, () -> transactionService.create(req, otherAgent));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
    }
}
