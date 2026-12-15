package com.sdt.parking.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long locationId;
    private Long spaceId;
    private Long userId;
    private String userName;
    private String userEmail;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status = "ACTIVE";

    protected Reservation() {
    }

    public Reservation(
            Long locationId,
            Long spaceId,
            Long userId,
            String userName,
            String userEmail,
            LocalDateTime start,
            LocalDateTime end) {
        this.locationId = locationId;
        this.spaceId = spaceId;
        this.userId = userId;
        this.userName = userName;
        this.userEmail = userEmail;
        this.startTime = start;
        this.endTime = end;
    }

    public Long getId() {
        return id;
    }

    public Long getLocationId() {
        return locationId;
    }

    public Long getSpaceId() {
        return spaceId;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

