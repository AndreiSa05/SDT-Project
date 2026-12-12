package com.sdt.smartparking.service;

import com.sdt.smartparking.domain.*;
import com.sdt.smartparking.events.*;
import com.sdt.smartparking.repository.*;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class ReservationService {
    private final ParkingLocationRepository locations; private final ReservationRepository reservations; private final ParkingEventSubject events;
    public ReservationService(ParkingLocationRepository locations, ReservationRepository reservations, ParkingEventSubject events){this.locations=locations;this.reservations=reservations;this.events=events;}
    public Reservation reserve(Long locationId, Long spaceId, User user, LocalDateTime start, LocalDateTime end){
        ParkingLocation location=locations.findById(locationId); ParkingSpace space=location.findSpace(spaceId); space.reserve();
        Reservation reservation=new Reservation(reservations.nextId(),user,location,space,start,end); reservations.save(reservation);
        events.publish(new ParkingEvent("RESERVATION_CREATED",reservation.getId(),LocalDateTime.now())); return reservation;
    }
    public Reservation find(Long id){return reservations.findById(id);}
    public void cancel(Long id){Reservation r=find(id);r.cancel();events.publish(new ParkingEvent("RESERVATION_CANCELLED",id,LocalDateTime.now()));}
}
