package com.sdt.parking.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
public class ParkingSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long reservationId;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private BigDecimal cost;
    private String status = "ACTIVE";
    private Long paymentId;
    private String paymentStatus;

    protected ParkingSession() {
    }

    public ParkingSession(Long reservationId) {
        this.reservationId = reservationId;
        this.entryTime = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Long getReservationId() {
        return reservationId;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    public BigDecimal getCost() {
        return cost;
    }

    public String getStatus() {
        return status;
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void complete(
            BigDecimal cost,
            LocalDateTime exit,
            Long paymentId,
            String paymentStatus) {
        this.cost = cost;
        this.exitTime = exit;
        this.paymentId = paymentId;
        this.paymentStatus = paymentStatus;
        this.status = "COMPLETED";
    }
}

