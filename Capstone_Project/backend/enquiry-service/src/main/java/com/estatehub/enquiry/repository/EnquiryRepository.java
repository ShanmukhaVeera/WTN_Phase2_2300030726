package com.estatehub.enquiry.repository;

import com.estatehub.enquiry.entity.PropertyEnquiry;
import com.estatehub.enquiry.entity.PropertyEnquiry.EnquiryStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EnquiryRepository extends JpaRepository<PropertyEnquiry, Long> {
    List<PropertyEnquiry> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    List<PropertyEnquiry> findByAgentIdOrderByCreatedAtDesc(Long agentId);
    List<PropertyEnquiry> findAllByOrderByCreatedAtDesc();
    long countByStatus(EnquiryStatus status);
}
