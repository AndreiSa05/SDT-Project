package com.sdt.smartparking.service;

import com.sdt.smartparking.builder.ParkingLocationBuilder;
import com.sdt.smartparking.domain.ParkingLocation;
import com.sdt.smartparking.repository.ParkingLocationRepository;
import org.springframework.stereotype.Service;

@Service
public class ParkingLocationService {
    private final ParkingLocationRepository repository;
    public ParkingLocationService(ParkingLocationRepository repository){this.repository=repository;}
    public ParkingLocation create(ParkingLocationBuilder builder){return repository.save(builder.build());}
    public ParkingLocation find(Long id){return repository.findById(id);}
}
