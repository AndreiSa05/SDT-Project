package com.sdt.smartparking.events;

import java.time.LocalDateTime;

public record ParkingEvent(String type, Long referenceId, LocalDateTime occurredAt) { }
