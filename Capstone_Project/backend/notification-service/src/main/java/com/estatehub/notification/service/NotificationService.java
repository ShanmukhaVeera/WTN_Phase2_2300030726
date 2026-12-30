package com.estatehub.notification.service;

import com.estatehub.notification.entity.NotificationRecord;
import com.estatehub.notification.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private final NotificationRepository repository;

    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public NotificationRecord create(Long recipientUserId, String topic, String eventType, String title, String message, Long refId) {
        NotificationRecord n = new NotificationRecord();
        n.setRecipientUserId(recipientUserId);
        n.setSourceTopic(topic);
        n.setEventType(eventType);
        n.setTitle(title);
        n.setMessage(message);
        n.setReferenceId(refId);
        n.setReadFlag(false);
        NotificationRecord saved = repository.save(n);
        log.info("Notification saved id={} recipient={} topic={} event={}", saved.getId(), recipientUserId, topic, eventType);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<NotificationRecord> getForUser(Long userId) {
        return repository.findByRecipientUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public List<NotificationRecord> getAll() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        return repository.countByRecipientUserIdAndReadFlagFalse(userId);
    }

    @Transactional
    public NotificationRecord markRead(Long id, Long userId, boolean isAdmin) {
        NotificationRecord n = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found"));
        if (!isAdmin && !userId.equals(n.getRecipientUserId())) {
            throw new SecurityException("Not allowed to modify this notification");
        }
        n.setReadFlag(true);
        return repository.save(n);
    }

    @Transactional
    public int markAllRead(Long userId) {
        List<NotificationRecord> unread = repository.findByRecipientUserIdOrderByCreatedAtDesc(userId)
                .stream().filter(n -> !n.isReadFlag()).toList();
        unread.forEach(n -> n.setReadFlag(true));
        repository.saveAll(unread);
        return unread.size();
    }
}
