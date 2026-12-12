package com.sdt.notification;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class SessionCompletedListener {
    private final NotificationRepository notifications;

    public SessionCompletedListener(NotificationRepository notifications) {
        this.notifications = notifications;
    }

    @RabbitListener(queues = RabbitConfiguration.QUEUE)
    public void receive(SessionCompletedEvent event) {
        String message = "Parking session " + event.sessionId()
                + " completed. Payment: " + event.amount()
                + " RON (" + event.paymentStatus() + ").";
        Notification notification = new Notification(
                event.sessionId(),
                event.userEmail(),
                event.eventType(),
                message);

        notifications.save(notification);
    }
}
