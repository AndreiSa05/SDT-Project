package com.sdt.smartparking.domain;

public class ParkingSpace {
    private final Long id;
    private final String number;
    private ParkingSpaceStatus status = ParkingSpaceStatus.AVAILABLE;

    public ParkingSpace(Long id, String number) { this.id = id; this.number = number; }
    public Long getId() { return id; }
    public String getNumber() { return number; }
    public ParkingSpaceStatus getStatus() { return status; }
    public void reserve() { if (status != ParkingSpaceStatus.AVAILABLE) throw new IllegalStateException("Space is not available"); status = ParkingSpaceStatus.RESERVED; }
    public void occupy() { status = ParkingSpaceStatus.OCCUPIED; }
    public void release() { status = ParkingSpaceStatus.AVAILABLE; }
}
