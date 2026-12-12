package com.sdt.notification;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SessionCompletedListenerTest {
    @Mock
    private NotificationRepository notifications;

    @InjectMocks
    private SessionCompletedListener listener;

    @Test
    void savesNotificationForCompletedSessionEvent() {
        SessionCompletedEvent event = new SessionCompletedEvent(
                "event-1",
                "SESSION_COMPLETED",
                12L,
                "driver@example.com",
                new BigDecimal("15.00"),
                "PAID");

        listener.receive(event);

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
