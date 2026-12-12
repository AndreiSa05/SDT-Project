package com.sdt.smartparking.controller;

import com.sdt.smartparking.domain.*;
import com.sdt.smartparking.dto.CreateReservationRequest;
import com.sdt.smartparking.service.ReservationService;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/reservations")
public class ReservationController {
    private final ReservationService service;
    public ReservationController(ReservationService service){this.service=service;}
    @PostMapping public Reservation reserve(@RequestBody CreateReservationRequest request){return service.reserve(request.locationId(),request.spaceId(),new User(request.userId(),request.userName(),request.userEmail()),request.start(),request.end());}
    @GetMapping("/{id}") public Reservation find(@PathVariable Long id){return service.find(id);}
    @DeleteMapping("/{id}") public void cancel(@PathVariable Long id){service.cancel(id);}
}
