package com.sdt.notification.messaging;

import java.math.BigDecimal;

public record SessionCompletedEvent(
        String eventId,
        String eventType,
        Long sessionId,
        String userEmail,
        BigDecimal amount,
        String paymentStatus) {
}
