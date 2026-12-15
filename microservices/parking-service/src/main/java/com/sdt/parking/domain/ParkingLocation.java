package com.sdt.parking.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
public class ParkingLocation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String address;
    private String pricingType;
    private BigDecimal price;

    @OneToMany(mappedBy = "location", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ParkingSpace> spaces = new ArrayList<>();

    protected ParkingLocation() {
    }

    public ParkingLocation(String name, String address, String pricingType, BigDecimal price) {
        this.name = name;
        this.address = address;
        this.pricingType = pricingType;
        this.price = price;
    }

    public void addSpace(ParkingSpace space) {
        spaces.add(space);
        space.setLocation(this);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public String getPricingType() {
        return pricingType;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public List<ParkingSpace> getSpaces() {
        return spaces;
    }
}

