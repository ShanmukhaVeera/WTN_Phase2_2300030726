package com.estatehub.property.repository;

import com.estatehub.property.entity.PropertyTransaction;
import com.estatehub.property.entity.PropertyTransaction.TransactionStatus;
import com.estatehub.property.entity.PropertyTransaction.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PropertyTransactionRepository extends JpaRepository<PropertyTransaction, Long> {
    List<PropertyTransaction> findByAgentIdOrderByCreatedAtDesc(Long agentId);
    List<PropertyTransaction> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    List<PropertyTransaction> findAllByOrderByCreatedAtDesc();
    long countByStatus(TransactionStatus status);
    long countByTransactionTypeAndStatus(TransactionType type, TransactionStatus status);
}
