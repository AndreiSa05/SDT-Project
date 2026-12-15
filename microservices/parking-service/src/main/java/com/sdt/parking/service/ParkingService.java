package com.sdt.parking.service;

import com.sdt.parking.domain.ParkingLocation;
import com.sdt.parking.domain.ParkingSession;
import com.sdt.parking.domain.ParkingSpace;
import com.sdt.parking.domain.Reservation;
import com.sdt.parking.dto.CreateLocationRequest;
import com.sdt.parking.dto.CreateReservationRequest;
import com.sdt.parking.dto.StartSessionRequest;
import com.sdt.parking.integration.messaging.ParkingEventPublisher;
import com.sdt.parking.integration.payment.PaymentClient;
import com.sdt.parking.repository.LocationRepository;
import com.sdt.parking.repository.ReservationRepository;
import com.sdt.parking.repository.SessionRepository;
import com.sdt.parking.repository.SpaceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ParkingService {
    private final LocationRepository locations;
    private final SpaceRepository spaces;
    private final ReservationRepository reservations;
    private final SessionRepository sessions;
    private final PaymentClient payments;
    private final ParkingEventPublisher events;

    public ParkingService(
            LocationRepository locations,
            SpaceRepository spaces,
            ReservationRepository reservations,
            SessionRepository sessions,
            PaymentClient payments,
            ParkingEventPublisher events) {
        this.locations = locations;
        this.spaces = spaces;
        this.reservations = reservations;
        this.sessions = sessions;
        this.payments = payments;
        this.events = events;
    }

    @Transactional
    public ParkingLocation createLocation(CreateLocationRequest request) {
        if (request.spaceNumbers() == null
                || request.spaceNumbers().isEmpty()
                || request.price() == null
                || request.price().signum() < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Provide spaces and a non-negative price");
        }

        String pricingType = "flat".equalsIgnoreCase(request.pricingType())
                ? "flat"
                : "hourly";
        ParkingLocation location = new ParkingLocation(
                request.name(),
                request.address(),
                pricingType,
                request.price());
        request.spaceNumbers().forEach(number -> location.addSpace(new ParkingSpace(number)));
        return locations.save(location);
    }

    public List<ParkingSpace> availableSpaces(Long locationId) {
        if (!locations.existsById(locationId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Location not found");
        }

        return spaces.findByLocation_Id(locationId).stream()
                .filter(space -> "AVAILABLE".equals(space.getStatus()))
                .toList();
    }

    @Transactional
    public Reservation reserve(CreateReservationRequest request) {
        if (request.start() == null
                || request.end() == null
                || !request.end().isAfter(request.start())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "end must be after start");
        }

        ParkingLocation location = locations.findById(request.locationId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Location not found"));
        ParkingSpace space = location.getSpaces().stream()
                .filter(candidate -> candidate.getId().equals(request.spaceId()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Space not found"));

        if (!"AVAILABLE".equals(space.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Space is not available");
        }

        space.setStatus("RESERVED");
        spaces.save(space);
        return reservations.save(new Reservation(
                location.getId(),
                space.getId(),
                request.userId(),
                request.userName(),
                request.userEmail(),
                request.start(),
                request.end()));
    }

    @Transactional
    public ParkingSession startSession(StartSessionRequest request) {
        Reservation reservation = reservations.findById(request.reservationId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Reservation not found"));

        if (!"ACTIVE".equals(reservation.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Reservation is not active");
        }

        ParkingSpace space = spaces.findById(reservation.getSpaceId()).orElseThrow();
        space.setStatus("OCCUPIED");
        spaces.save(space);
        return sessions.save(new ParkingSession(reservation.getId()));
    }

    @Transactional
    public ParkingSession endSession(Long sessionId) {
        ParkingSession session = sessions.findById(sessionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Session not found"));

        if (!"ACTIVE".equals(session.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Session is not active");
        }

        Reservation reservation = reservations.findById(session.getReservationId())
                .orElseThrow();
        ParkingLocation location = locations.findById(reservation.getLocationId())
                .orElseThrow();
        LocalDateTime exitTime = LocalDateTime.now();
        long minutes = Math.max(
                1,
                Duration.between(session.getEntryTime(), exitTime).toMinutes());
        BigDecimal amount = "flat".equals(location.getPricingType())
                ? location.getPrice()
                : location.getPrice().multiply(BigDecimal.valueOf((minutes + 59) / 60));

        PaymentClient.PaymentResponse payment = payments.pay(sessionId, amount);
        session.complete(amount, exitTime, payment.id(), payment.status());
        sessions.save(session);

        reservation.setStatus("COMPLETED");
        reservations.save(reservation);
        spaces.findById(reservation.getSpaceId()).ifPresent(space -> {
            space.setStatus("AVAILABLE");
            spaces.save(space);
        });
        events.sessionCompleted(sessionId, reservation.getUserEmail(), amount, payment.status());
        return session;
    }

    public Reservation findReservation(Long reservationId) {
        return reservations.findById(reservationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Reservation not found"));
    }

    public ParkingSession findSession(Long sessionId) {
        return sessions.findById(sessionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Session not found"));
    }
}
