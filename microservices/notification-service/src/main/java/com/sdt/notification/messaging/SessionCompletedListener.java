package com.sdt.notification.messaging;

import com.sdt.notification.service.NotificationService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class SessionCompletedListener {
    private final NotificationService notifications;

    public SessionCompletedListener(NotificationService notifications) {
        this.notifications = notifications;
    }

    @RabbitListener(queues = RabbitConfiguration.QUEUE)
    public void receive(SessionCompletedEvent event) {
        notifications.recordSessionCompleted(event);
    }
}
