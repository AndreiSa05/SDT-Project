package com.sdt.parking.controller;

import com.sdt.parking.domain.ParkingLocation;
import com.sdt.parking.domain.ParkingSession;
import com.sdt.parking.domain.ParkingSpace;
import com.sdt.parking.domain.Reservation;
import com.sdt.parking.dto.CreateLocationRequest;
import com.sdt.parking.dto.CreateReservationRequest;
import com.sdt.parking.dto.StartSessionRequest;
import com.sdt.parking.service.ParkingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ParkingController {
    private final ParkingService parking;

    public ParkingController(ParkingService parking) {
        this.parking = parking;
    }

    @PostMapping("/locations")
    public ParkingLocation createLocation(@RequestBody CreateLocationRequest request) {
        return parking.createLocation(request);
    }

    @GetMapping("/locations/{id}/spaces/available")
    public List<ParkingSpace> available(@PathVariable Long id) {
        return parking.availableSpaces(id);
    }

    @PostMapping("/reservations")
    public Reservation reserve(@RequestBody CreateReservationRequest request) {
        return parking.reserve(request);
    }

    @PostMapping("/sessions")
    public ParkingSession start(@RequestBody StartSessionRequest request) {
        return parking.startSession(request);
    }

    @PostMapping("/sessions/{id}/end")
    public ParkingSession end(@PathVariable Long id) {
        return parking.endSession(id);
    }

    @GetMapping("/reservations/{id}")
    public Reservation reservation(@PathVariable Long id) {
        return parking.findReservation(id);
    }

    @GetMapping("/sessions/{id}")
    public ParkingSession session(@PathVariable Long id) {
        return parking.findSession(id);
    }
}
