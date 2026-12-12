package com.sdt.parking;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ParkingControllerTest {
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
    private ParkingController controller;

    @Test
    void reservationMarksAvailableSpaceAsReserved() {
        ParkingLocation location = org.mockito.Mockito.mock(ParkingLocation.class);
        ParkingSpace space = org.mockito.Mockito.mock(ParkingSpace.class);
        LocalDateTime start = LocalDateTime.now().plusHours(1);
        LocalDateTime end = start.plusHours(2);

        when(locations.findById(1L)).thenReturn(Optional.of(location));
        when(location.getId()).thenReturn(1L);
        when(location.getSpaces()).thenReturn(List.of(space));
        when(space.getId()).thenReturn(7L);
        when(space.getStatus()).thenReturn("AVAILABLE");
        when(reservations.save(any(Reservation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Reservation result = controller.reserve(new ParkingController.CreateReservation(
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
        ParkingLocation location = org.mockito.Mockito.mock(ParkingLocation.class);
        ParkingSpace space = org.mockito.Mockito.mock(ParkingSpace.class);
        LocalDateTime start = LocalDateTime.now().plusHours(1);

        when(locations.findById(1L)).thenReturn(Optional.of(location));
        when(location.getSpaces()).thenReturn(List.of(space));
        when(space.getId()).thenReturn(7L);
        when(space.getStatus()).thenReturn("RESERVED");

        assertThrows(
                ResponseStatusException.class,
                () -> controller.reserve(new ParkingController.CreateReservation(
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
        Reservation reservation = org.mockito.Mockito.mock(Reservation.class);
        ParkingSpace space = org.mockito.Mockito.mock(ParkingSpace.class);

        when(reservations.findById(3L)).thenReturn(Optional.of(reservation));
        when(reservation.getStatus()).thenReturn("ACTIVE");
        when(reservation.getId()).thenReturn(3L);
        when(reservation.getSpaceId()).thenReturn(7L);
        when(spaces.findById(7L)).thenReturn(Optional.of(space));
        when(sessions.save(any(ParkingSession.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ParkingSession session = controller.start(new ParkingController.StartSession(3L));

        assertEquals(3L, session.getReservationId());
        assertEquals("ACTIVE", session.getStatus());
        verify(space).setStatus("OCCUPIED");
        verify(spaces).save(space);
        verify(sessions).save(any(ParkingSession.class));
    }
}
