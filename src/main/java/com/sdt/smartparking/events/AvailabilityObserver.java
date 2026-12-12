package com.sdt.smartparking.events;

import org.springframework.stereotype.Component;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class AvailabilityObserver implements ParkingEventObserver {
    private final AtomicInteger handledEvents = new AtomicInteger();
    public void update(ParkingEvent event){handledEvents.incrementAndGet();}
    public int getHandledEvents(){return handledEvents.get();}
}
