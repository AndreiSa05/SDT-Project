package com.sdt.smartparking.events;

import org.springframework.stereotype.Component;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class UserNotificationObserver implements ParkingEventObserver {
    private final List<String> messages = new CopyOnWriteArrayList<>();
    public void update(ParkingEvent event){messages.add(event.type()+" notification for #"+event.referenceId());}
    public List<String> getMessages(){return List.copyOf(messages);}
}
