package com.sdt.parking.repository;

import com.sdt.parking.domain.ParkingLocation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LocationRepository extends JpaRepository<ParkingLocation, Long> {
}
