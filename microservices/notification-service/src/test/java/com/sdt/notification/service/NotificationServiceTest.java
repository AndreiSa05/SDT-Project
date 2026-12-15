package com.sdt.notification.service;

import com.sdt.notification.domain.Notification;
import com.sdt.notification.messaging.SessionCompletedEvent;
import com.sdt.notification.repository.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {
    @Mock
    private NotificationRepository notifications;

    @InjectMocks
    private NotificationService service;

    @Test
    void recordsNotificationFromSessionCompletionEvent() {
        SessionCompletedEvent event = new SessionCompletedEvent(
                "event-1",
                "SESSION_COMPLETED",
                12L,
                "driver@example.com",
                new BigDecimal("15.00"),
                "PAID");
        when(notifications.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.recordSessionCompleted(event);

        ArgumentCaptor<Notification> savedNotification =
                ArgumentCaptor.forClass(Notification.class);
        verify(notifications).save(savedNotification.capture());

        Notification notification = savedNotification.getValue();
        assertEquals(12L, notification.getSessionId());
        assertEquals("driver@example.com", notification.getUserEmail());
        assertEquals("SESSION_COMPLETED", notification.getEventType());
        assertEquals(
                "Parking session 12 completed. Payment: 15.00 RON (PAID).",
                notification.getMessage());
    }
}
