package com.sdt.parking.service;

import com.sdt.parking.domain.ParkingLocation;
import com.sdt.parking.domain.ParkingSession;
import com.sdt.parking.domain.ParkingSpace;
import com.sdt.parking.domain.Reservation;
import com.sdt.parking.dto.CreateReservationRequest;
import com.sdt.parking.dto.StartSessionRequest;
import com.sdt.parking.integration.messaging.ParkingEventPublisher;
import com.sdt.parking.integration.payment.PaymentClient;
import com.sdt.parking.repository.LocationRepository;
import com.sdt.parking.repository.ReservationRepository;
import com.sdt.parking.repository.SessionRepository;
import com.sdt.parking.repository.SpaceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ParkingServiceTest {
    @Mock
    private LocationRepository locations;

    @Mock
    private SpaceRepository spaces;

    @Mock
    private ReservationRepository reservations;

    @Mock
    private SessionRepository sessions;

    @Mock
    private PaymentClient payments;

    @Mock
    private ParkingEventPublisher events;

    @InjectMocks
    private ParkingService parking;

    @Test
    void reservationMarksAvailableSpaceAsReserved() {
        ParkingLocation location = mock(ParkingLocation.class);
        ParkingSpace space = mock(ParkingSpace.class);
        LocalDateTime start = LocalDateTime.now().plusHours(1);
        LocalDateTime end = start.plusHours(2);

        when(locations.findById(1L)).thenReturn(Optional.of(location));
        when(location.getId()).thenReturn(1L);
        when(location.getSpaces()).thenReturn(List.of(space));
        when(space.getId()).thenReturn(7L);
        when(space.getStatus()).thenReturn("AVAILABLE");
        when(reservations.save(any(Reservation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Reservation result = parking.reserve(new CreateReservationRequest(
                1L, 7L, 10L, "Andrei", "andrei@example.com", start, end));

        assertEquals(1L, result.getLocationId());
        assertEquals(7L, result.getSpaceId());
        assertEquals(10L, result.getUserId());
        assertEquals("ACTIVE", result.getStatus());
        verify(space).setStatus("RESERVED");
        verify(spaces).save(space);
        verify(reservations).save(any(Reservation.class));
    }

    @Test
    void reservationRejectsSpaceThatIsAlreadyReserved() {
        ParkingLocation location = mock(ParkingLocation.class);
        ParkingSpace space = mock(ParkingSpace.class);
        LocalDateTime start = LocalDateTime.now().plusHours(1);

        when(locations.findById(1L)).thenReturn(Optional.of(location));
        when(location.getSpaces()).thenReturn(List.of(space));
        when(space.getId()).thenReturn(7L);
        when(space.getStatus()).thenReturn("RESERVED");

        assertThrows(
                ResponseStatusException.class,
                () -> parking.reserve(new CreateReservationRequest(
                        1L,
                        7L,
                        10L,
                        "Andrei",
                        "andrei@example.com",
                        start,
                        start.plusHours(2))));

        verify(reservations, never()).save(any(Reservation.class));
    }

    @Test
    void sessionStartMarksReservedSpaceAsOccupied() {
        Reservation reservation = mock(Reservation.class);
        ParkingSpace space = mock(ParkingSpace.class);

        when(reservations.findById(3L)).thenReturn(Optional.of(reservation));
        when(reservation.getStatus()).thenReturn("ACTIVE");
        when(reservation.getId()).thenReturn(3L);
        when(reservation.getSpaceId()).thenReturn(7L);
        when(spaces.findById(7L)).thenReturn(Optional.of(space));
        when(sessions.save(any(ParkingSession.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ParkingSession session = parking.startSession(new StartSessionRequest(3L));

        assertEquals(3L, session.getReservationId());
        assertEquals("ACTIVE", session.getStatus());
        verify(space).setStatus("OCCUPIED");
        verify(spaces).save(space);
        verify(sessions).save(any(ParkingSession.class));
    }

    @Test
    void endingSessionRequestsPaymentAndPublishesCompletionEvent() {
        ParkingSession session = mock(ParkingSession.class);
        Reservation reservation = mock(Reservation.class);
        ParkingLocation location = mock(ParkingLocation.class);
        ParkingSpace space = mock(ParkingSpace.class);
        LocalDateTime entryTime = LocalDateTime.now().minusMinutes(30);
        PaymentClient.PaymentResponse payment = new PaymentClient.PaymentResponse(
                9L, 2L, new BigDecimal("10.00"), "PAID", "sim-txn-2");

        when(sessions.findById(2L)).thenReturn(Optional.of(session));
        when(session.getStatus()).thenReturn("ACTIVE");
        when(session.getReservationId()).thenReturn(3L);
        when(session.getEntryTime()).thenReturn(entryTime);
        when(reservations.findById(3L)).thenReturn(Optional.of(reservation));
        when(reservation.getLocationId()).thenReturn(1L);
        when(reservation.getSpaceId()).thenReturn(7L);
        when(reservation.getUserEmail()).thenReturn("andrei@example.com");
        when(locations.findById(1L)).thenReturn(Optional.of(location));
        when(location.getPricingType()).thenReturn("hourly");
        when(location.getPrice()).thenReturn(new BigDecimal("10.00"));
        when(payments.pay(eq(2L), any(BigDecimal.class))).thenReturn(payment);
        when(spaces.findById(7L)).thenReturn(Optional.of(space));

        parking.endSession(2L);

        verify(payments).pay(2L, new BigDecimal("10.00"));
        verify(session).complete(
                eq(new BigDecimal("10.00")),
                any(LocalDateTime.class),
                eq(9L),
                eq("PAID"));
        verify(space).setStatus("AVAILABLE");
        verify(events).sessionCompleted(
                2L,
                "andrei@example.com",
                new BigDecimal("10.00"),
                "PAID");
    }
}
