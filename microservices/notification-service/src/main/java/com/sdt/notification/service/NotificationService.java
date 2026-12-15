package com.sdt.notification.service;

import com.sdt.notification.domain.Notification;
import com.sdt.notification.messaging.SessionCompletedEvent;
import com.sdt.notification.repository.NotificationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {
    private final NotificationRepository notifications;

    public NotificationService(NotificationRepository notifications) {
        this.notifications = notifications;
    }

    public List<Notification> findAll() {
        return notifications.findAllByOrderByReceivedAtDesc();
    }

    public Notification recordSessionCompleted(SessionCompletedEvent event) {
        String message = "Parking session " + event.sessionId()
                + " completed. Payment: " + event.amount()
                + " RON (" + event.paymentStatus() + ").";
        return notifications.save(new Notification(
                event.sessionId(),
                event.userEmail(),
                event.eventType(),
                message));
    }
}
