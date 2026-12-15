package com.sdt.parking.repository;

import com.sdt.parking.domain.ParkingSpace;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpaceRepository extends JpaRepository<ParkingSpace, Long> {
    List<ParkingSpace> findByLocation_Id(Long locationId);
}
