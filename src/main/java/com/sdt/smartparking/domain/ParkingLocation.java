package com.sdt.smartparking.domain;

import com.sdt.smartparking.pricing.PricingStrategy;
import java.util.List;

public class ParkingLocation {
    private final Long id;
    private final String name;
    private final String address;
    private final List<ParkingSpace> spaces;
    private final PricingStrategy pricingStrategy;

    public ParkingLocation(Long id, String name, String address, List<ParkingSpace> spaces, PricingStrategy pricingStrategy) {
        this.id = id; this.name = name; this.address = address; this.spaces = spaces; this.pricingStrategy = pricingStrategy;
    }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public List<ParkingSpace> getSpaces() { return spaces; }
    public PricingStrategy getPricingStrategy() { return pricingStrategy; }
    public ParkingSpace findSpace(Long spaceId) { return spaces.stream().filter(s -> s.getId().equals(spaceId)).findFirst().orElseThrow(() -> new IllegalArgumentException("Space not found")); }
}
