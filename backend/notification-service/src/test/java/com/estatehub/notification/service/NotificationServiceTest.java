package com.estatehub.notification.service;

import com.estatehub.notification.entity.NotificationRecord;
import com.estatehub.notification.repository.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock private NotificationRepository repository;
    @InjectMocks private NotificationService service;

    @Test
    void create_savesUnreadNotification() {
        when(repository.save(any(NotificationRecord.class))).thenAnswer(inv -> {
            NotificationRecord n = inv.getArgument(0);
            n.setId(1L);
            return n;
        });

        NotificationRecord saved = service.create(
                4L, "visit.events", "VISIT_SCHEDULED", "Visit Scheduled", "Your visit is pending", 21L
        );

        assertEquals(1L, saved.getId());
        assertFalse(saved.isReadFlag());
        assertEquals("visit.events", saved.getSourceTopic());
    }

    @Test
    void markRead_byOwner_setsReadFlagTrue() {
        NotificationRecord rec = new NotificationRecord();
        rec.setId(1L);
        rec.setRecipientUserId(4L);
        rec.setReadFlag(false);
        when(repository.findById(1L)).thenReturn(Optional.of(rec));
        when(repository.save(any(NotificationRecord.class))).thenAnswer(inv -> inv.getArgument(0));

        NotificationRecord updated = service.markRead(1L, 4L, false);

        assertTrue(updated.isReadFlag());
    }

    @Test
    void markRead_byOtherUser_throwsSecurityException() {
        NotificationRecord rec = new NotificationRecord();
        rec.setId(1L);
        rec.setRecipientUserId(4L);
        when(repository.findById(1L)).thenReturn(Optional.of(rec));

        assertThrows(SecurityException.class, () -> service.markRead(1L, 99L, false));
    }

    @Test
    void markAllRead_updatesOnlyUnread() {
        NotificationRecord unread = new NotificationRecord();
        unread.setReadFlag(false);
        NotificationRecord read = new NotificationRecord();
        read.setReadFlag(true);
        when(repository.findByRecipientUserIdOrderByCreatedAtDesc(4L)).thenReturn(List.of(unread, read));

        int count = service.markAllRead(4L);

        assertEquals(1, count);
        assertTrue(unread.isReadFlag());
        verify(repository).saveAll(List.of(unread));
    }
}
