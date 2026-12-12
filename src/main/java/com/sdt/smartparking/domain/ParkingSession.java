package com.sdt.smartparking.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ParkingSession {
    private final Long id; private final Reservation reservation; private final LocalDateTime entryTime;
    private LocalDateTime exitTime; private BigDecimal cost; private SessionStatus status = SessionStatus.ACTIVE; private Payment payment;
    public ParkingSession(Long id, Reservation reservation, LocalDateTime entryTime){this.id=id;this.reservation=reservation;this.entryTime=entryTime;}
    public Long getId(){return id;} public Reservation getReservation(){return reservation;} public LocalDateTime getEntryTime(){return entryTime;} public LocalDateTime getExitTime(){return exitTime;} public BigDecimal getCost(){return cost;} public SessionStatus getStatus(){return status;} public Payment getPayment(){return payment;}
    public void complete(LocalDateTime exitTime, BigDecimal cost, Payment payment){this.exitTime=exitTime;this.cost=cost;this.payment=payment;this.status=SessionStatus.COMPLETED;reservation.complete();}
}
