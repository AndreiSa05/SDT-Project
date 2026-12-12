package com.sdt.smartparking.builder;

import com.sdt.smartparking.domain.ParkingLocation;
import com.sdt.smartparking.domain.ParkingSpace;
import com.sdt.smartparking.pricing.PricingStrategy;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

public class ParkingLocationBuilder {
    private static final AtomicLong IDS = new AtomicLong(1);
    private String name; private String address; private final List<ParkingSpace> spaces = new ArrayList<>(); private PricingStrategy pricingStrategy;
    public ParkingLocationBuilder withName(String name){this.name=name;return this;}
    public ParkingLocationBuilder withAddress(String address){this.address=address;return this;}
    public ParkingLocationBuilder addSpace(ParkingSpace space){spaces.add(space);return this;}
    public ParkingLocationBuilder withPricingStrategy(PricingStrategy strategy){pricingStrategy=strategy;return this;}
    public ParkingLocation build(){
        if(name==null || address==null || spaces.isEmpty() || pricingStrategy==null) throw new IllegalStateException("Location requires name, address, spaces and pricing strategy");
        return new ParkingLocation(IDS.getAndIncrement(), name, address, List.copyOf(spaces), pricingStrategy);
    }
}
