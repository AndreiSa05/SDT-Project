package com.sdt.smartparking.repository;

import com.sdt.smartparking.domain.ParkingLocation;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class ParkingLocationRepository {
    private final Map<Long,ParkingLocation> data=new ConcurrentHashMap<>();
    public ParkingLocation save(ParkingLocation location){data.put(location.getId(),location);return location;}
    public ParkingLocation findById(Long id){return Optional.ofNullable(data.get(id)).orElseThrow(() -> new NoSuchElementException("Location not found"));}
}
