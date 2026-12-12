package com.sdt.parking;

import org.springframework.data.jpa.repository.JpaRepository;

interface LocationRepository extends JpaRepository<ParkingLocation, Long> {
}

interface SpaceRepository extends JpaRepository<ParkingSpace, Long> {
    java.util.List<ParkingSpace> findByLocation_Id(Long locationId);
}

interface ReservationRepository extends JpaRepository<Reservation, Long> {
}

interface SessionRepository extends JpaRepository<ParkingSession, Long> {
}
