package com.estatehub.notification.repository;

import com.estatehub.notification.entity.NotificationRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<NotificationRecord, Long> {
    List<NotificationRecord> findByRecipientUserIdOrderByCreatedAtDesc(Long recipientUserId);
    List<NotificationRecord> findAllByOrderByCreatedAtDesc();
    long countByRecipientUserIdAndReadFlagFalse(Long recipientUserId);
}
