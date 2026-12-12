package com.sdt.smartparking.events;

import org.springframework.stereotype.Component;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class ParkingEventSubject {
    private final List<ParkingEventObserver> observers = new CopyOnWriteArrayList<>();
    public ParkingEventSubject(List<ParkingEventObserver> observers){this.observers.addAll(observers);}
    public void subscribe(ParkingEventObserver observer){observers.add(observer);}
    public void publish(ParkingEvent event){observers.forEach(observer -> observer.update(event));}
}
