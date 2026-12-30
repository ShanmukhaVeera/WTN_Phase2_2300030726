package com.estatehub.visit.repository;

import com.estatehub.visit.entity.SiteVisit;
import com.estatehub.visit.entity.SiteVisit.VisitStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface SiteVisitRepository extends JpaRepository<SiteVisit, Long> {
    List<SiteVisit> findByCustomerIdOrderByVisitDateDescCreatedAtDesc(Long customerId);
    List<SiteVisit> findByAgentIdOrderByVisitDateDescCreatedAtDesc(Long agentId);
    List<SiteVisit> findAllByOrderByVisitDateDescCreatedAtDesc();
    boolean existsByPropertyIdAndVisitDateAndTimeSlotAndStatusIn(
            Long propertyId, LocalDate visitDate, String timeSlot, Collection<VisitStatus> statuses);
    long countByStatus(VisitStatus status);
}
