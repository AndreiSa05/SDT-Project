package com.sdt.smartparking.service;

import com.sdt.smartparking.domain.*;
import com.sdt.smartparking.events.*;
import com.sdt.smartparking.payment.PaymentGateway;
import com.sdt.smartparking.repository.ParkingSessionRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class ParkingSessionService {
    private final ParkingSessionRepository sessions; private final ReservationService reservations; private final PaymentGateway payments; private final ParkingEventSubject events;
    public ParkingSessionService(ParkingSessionRepository sessions, ReservationService reservations, PaymentGateway payments, ParkingEventSubject events){this.sessions=sessions;this.reservations=reservations;this.payments=payments;this.events=events;}
    public ParkingSession start(Long reservationId){Reservation r=reservations.find(reservationId);r.getSpace().occupy();ParkingSession s=new ParkingSession(sessions.nextId(),r,LocalDateTime.now());return sessions.save(s);}
    public ParkingSession end(Long sessionId){ParkingSession s=sessions.findById(sessionId);LocalDateTime exit=LocalDateTime.now();var cost=s.getReservation().getLocation().getPricingStrategy().calculateCost(s.getEntryTime(),exit);Payment payment=payments.pay(cost,"session-"+sessionId);s.complete(exit,cost,payment);s.getReservation().getSpace().release();events.publish(new ParkingEvent("SESSION_COMPLETED",sessionId,exit));return s;}
}
