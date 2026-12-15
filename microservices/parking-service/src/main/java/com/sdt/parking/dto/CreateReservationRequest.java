package com.sdt.parking.dto;

import java.time.LocalDateTime;

public record CreateReservationRequest(
        Long locationId,
        Long spaceId,
        Long userId,
        String userName,
        String userEmail,
        LocalDateTime start,
        LocalDateTime end) {
}
