package com.sdt.parking;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ParkingController {
    private final LocationRepository locations;
    private final SpaceRepository spaces;
    private final ReservationRepository reservations;
    private final SessionRepository sessions;
    private final PaymentClient payments;
    private final ParkingEventPublisher events;

    public ParkingController(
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

    @PostMapping("/locations")
    @Transactional
    public ParkingLocation createLocation(@RequestBody CreateLocation request) {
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

    @GetMapping("/locations/{id}/spaces/available")
    public List<ParkingSpace> available(@PathVariable Long id) {
        if (!locations.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Location not found");
        }

        return spaces.findByLocation_Id(id).stream()
                .filter(space -> "AVAILABLE".equals(space.getStatus()))
                .toList();
    }

    @PostMapping("/reservations")
    @Transactional
    public Reservation reserve(@RequestBody CreateReservation request) {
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

    @PostMapping("/sessions")
    @Transactional
    public ParkingSession start(@RequestBody StartSession request) {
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

    @PostMapping("/sessions/{id}/end")
    @Transactional
    public ParkingSession end(@PathVariable Long id) {
        ParkingSession session = sessions.findById(id)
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

        PaymentClient.PaymentResponse payment = payments.pay(id, amount);
        session.complete(amount, exitTime, payment.id(), payment.status());
        sessions.save(session);

        reservation.setStatus("COMPLETED");
        reservations.save(reservation);
        spaces.findById(reservation.getSpaceId()).ifPresent(space -> {
            space.setStatus("AVAILABLE");
            spaces.save(space);
        });
        events.sessionCompleted(id, reservation.getUserEmail(), amount, payment.status());
        return session;
    }

    @GetMapping("/reservations/{id}")
    public Reservation reservation(@PathVariable Long id) {
        return reservations.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Reservation not found"));
    }

    @GetMapping("/sessions/{id}")
    public ParkingSession session(@PathVariable Long id) {
        return sessions.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Session not found"));
    }

    public record CreateLocation(
            String name,
            String address,
            List<String> spaceNumbers,
            String pricingType,
            BigDecimal price) {
    }

    public record CreateReservation(
            Long locationId,
            Long spaceId,
            Long userId,
            String userName,
            String userEmail,
            LocalDateTime start,
            LocalDateTime end) {
    }

    public record StartSession(Long reservationId) {
    }
}
