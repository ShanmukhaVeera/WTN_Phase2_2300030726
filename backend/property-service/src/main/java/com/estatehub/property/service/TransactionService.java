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
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class TransactionService {

    private final PropertyTransactionRepository transactionRepository;
    private final PropertyService propertyService;
    private final PropertyEventProducer eventProducer;

    public TransactionService(
            PropertyTransactionRepository transactionRepository,
            PropertyService propertyService,
            PropertyEventProducer eventProducer) {
        this.transactionRepository = transactionRepository;
        this.propertyService = propertyService;
        this.eventProducer = eventProducer;
    }

    @Transactional
    public TransactionResponse create(CreateTransactionRequest req, AuthenticatedUser agent) {
        Property property = propertyService.findEntity(req.propertyId());
        boolean isAdmin = "ADMIN".equalsIgnoreCase(agent.role());
        if (!isAdmin && !property.getAgentId().equals(agent.userId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only the listing agent or admin can record a rental/sale agreement");
        }

        PropertyTransaction tx = new PropertyTransaction();
        tx.setPropertyId(property.getId());
        tx.setPropertyTitle(property.getTitle());
        tx.setAgentId(property.getAgentId());
        tx.setAgentName(property.getAgentName());
        tx.setCustomerId(req.customerId());
        tx.setCustomerName(req.customerName().trim());
        tx.setCustomerEmail(req.customerEmail().trim());
        tx.setTransactionType(req.transactionType());
        tx.setStatus(TransactionStatus.PENDING);
        tx.setAgreedAmount(req.agreedAmount());
        tx.setSecurityDeposit(req.securityDeposit());
        tx.setStartDate(req.startDate());
        tx.setEndDate(req.endDate());
        tx.setNotes(req.notes());
        tx.setReferenceNumber("EH-" + req.transactionType().name() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

        PropertyTransaction saved = transactionRepository.save(tx);
        propertyService.markPropertyStatusInternal(property, PropertyStatus.UNDER_OFFER);
        publishEvent("TRANSACTION_CREATED", saved);
        return toResponse(saved);
    }

    @Transactional
    public TransactionResponse updateStatus(Long id, UpdateTransactionStatusRequest req, AuthenticatedUser currentUser) {
        PropertyTransaction tx = transactionRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Transaction not found"));
        boolean isAdmin = "ADMIN".equalsIgnoreCase(currentUser.role());
        if (!isAdmin && !tx.getAgentId().equals(currentUser.userId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Not allowed to update this transaction");
        }

        tx.setStatus(req.status());
        if (req.notes() != null && !req.notes().isBlank()) {
            tx.setNotes(req.notes());
        }
        PropertyTransaction saved = transactionRepository.save(tx);

        Property property = propertyService.findEntity(tx.getPropertyId());
        if (req.status() == TransactionStatus.COMPLETED || req.status() == TransactionStatus.ACTIVE) {
            PropertyStatus nextStatus = tx.getTransactionType() == TransactionType.RENT
                    ? PropertyStatus.RENTED
                    : PropertyStatus.SOLD;
            propertyService.markPropertyStatusInternal(property, nextStatus);
        } else if (req.status() == TransactionStatus.CANCELLED) {
            propertyService.markPropertyStatusInternal(property, PropertyStatus.AVAILABLE);
        }

        publishEvent("TRANSACTION_" + req.status().name(), saved);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> listMyTransactions(AuthenticatedUser user) {
        if ("ADMIN".equalsIgnoreCase(user.role())) {
            return transactionRepository.findAllByOrderByCreatedAtDesc().stream().map(this::toResponse).toList();
        }
        if ("AGENT".equalsIgnoreCase(user.role())) {
            return transactionRepository.findByAgentIdOrderByCreatedAtDesc(user.userId()).stream().map(this::toResponse).toList();
        }
        return transactionRepository.findByCustomerIdOrderByCreatedAtDesc(user.userId()).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> listAll() {
        return transactionRepository.findAllByOrderByCreatedAtDesc().stream().map(this::toResponse).toList();
    }

    private void publishEvent(String eventType, PropertyTransaction tx) {
        eventProducer.publishTransactionEvent(new TransactionEvent(
                eventType, tx.getId(), tx.getReferenceNumber(), tx.getPropertyId(), tx.getPropertyTitle(),
                tx.getAgentId(), tx.getAgentName(), tx.getCustomerId(), tx.getCustomerName(),
                tx.getCustomerEmail(), tx.getTransactionType().name(), tx.getStatus().name(),
                tx.getAgreedAmount(), Instant.now()
        ));
    }

    private TransactionResponse toResponse(PropertyTransaction tx) {
        return new TransactionResponse(
                tx.getId(), tx.getPropertyId(), tx.getPropertyTitle(), tx.getAgentId(), tx.getAgentName(),
                tx.getCustomerId(), tx.getCustomerName(), tx.getCustomerEmail(), tx.getTransactionType(),
                tx.getStatus(), tx.getAgreedAmount(), tx.getSecurityDeposit(), tx.getStartDate(),
                tx.getEndDate(), tx.getNotes(), tx.getReferenceNumber(), tx.getCreatedAt(), tx.getUpdatedAt()
        );
    }
}
