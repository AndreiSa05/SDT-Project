package com.sdt.smartparking.domain;

import java.time.LocalDateTime;

public class Reservation {
    private final Long id; private final User user; private final ParkingLocation location; private final ParkingSpace space; private final LocalDateTime startTime; private final LocalDateTime endTime;
    private ReservationStatus status = ReservationStatus.ACTIVE;
    public Reservation(Long id, User user, ParkingLocation location, ParkingSpace space, LocalDateTime startTime, LocalDateTime endTime) { this.id=id; this.user=user; this.location=location; this.space=space; this.startTime=startTime; this.endTime=endTime; }
    public Long getId(){return id;} public User getUser(){return user;} public ParkingLocation getLocation(){return location;} public ParkingSpace getSpace(){return space;} public LocalDateTime getStartTime(){return startTime;} public LocalDateTime getEndTime(){return endTime;} public ReservationStatus getStatus(){return status;}
    public void cancel(){status=ReservationStatus.CANCELLED; space.release();} public void complete(){status=ReservationStatus.COMPLETED;}
}
