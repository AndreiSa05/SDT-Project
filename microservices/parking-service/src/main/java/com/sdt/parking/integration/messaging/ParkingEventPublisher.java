package com.sdt.parking.integration.messaging;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Configuration
class ParkingRabbitConfiguration {
    static final String QUEUE = "parking.session.completed";

    @Bean
    Queue sessionCompletedQueue() {
        return QueueBuilder.durable(QUEUE).build();
    }

    @Bean
    Jackson2JsonMessageConverter parkingMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}

@Component
public class ParkingEventPublisher {
    private final RabbitTemplate rabbit;

    public ParkingEventPublisher(RabbitTemplate rabbit) {
        this.rabbit = rabbit;
    }

    public void sessionCompleted(
            Long sessionId,
            String userEmail,
            BigDecimal amount,
            String paymentStatus) {
        SessionCompletedEvent event = new SessionCompletedEvent(
                UUID.randomUUID().toString(),
                "SESSION_COMPLETED",
                sessionId,
                userEmail,
                amount,
                paymentStatus);
        rabbit.convertAndSend(ParkingRabbitConfiguration.QUEUE, event);
    }

    record SessionCompletedEvent(
            String eventId,
            String eventType,
            Long sessionId,
            String userEmail,
            BigDecimal amount,
            String paymentStatus) {
    }
}
