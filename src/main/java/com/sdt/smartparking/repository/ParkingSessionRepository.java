package com.sdt.smartparking.repository;

import com.sdt.smartparking.domain.ParkingSession;
import org.springframework.stereotype.Repository;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class ParkingSessionRepository {
    private final Map<Long,ParkingSession> data=new ConcurrentHashMap<>(); private final AtomicLong ids=new AtomicLong(1);
    public ParkingSession save(ParkingSession session){data.put(session.getId(),session);return session;}
    public Long nextId(){return ids.getAndIncrement();}
    public ParkingSession findById(Long id){return Optional.ofNullable(data.get(id)).orElseThrow(() -> new NoSuchElementException("Session not found"));}
}
