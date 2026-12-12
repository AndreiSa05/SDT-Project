package com.sdt.smartparking.repository;

import com.sdt.smartparking.domain.Reservation;
import org.springframework.stereotype.Repository;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class ReservationRepository {
    private final Map<Long,Reservation> data=new ConcurrentHashMap<>(); private final AtomicLong ids=new AtomicLong(1);
    public Reservation save(Reservation reservation){if(reservation.getId()==null) throw new IllegalArgumentException("Reservation id required"); data.put(reservation.getId(),reservation);return reservation;}
    public Long nextId(){return ids.getAndIncrement();}
    public Reservation findById(Long id){return Optional.ofNullable(data.get(id)).orElseThrow(() -> new NoSuchElementException("Reservation not found"));}
}
