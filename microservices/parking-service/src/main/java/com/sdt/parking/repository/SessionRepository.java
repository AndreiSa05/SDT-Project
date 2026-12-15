package com.sdt.parking.repository;

import com.sdt.parking.domain.ParkingSession;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SessionRepository extends JpaRepository<ParkingSession, Long> {
}
