package com.sdt.smartparking.controller;

import com.sdt.smartparking.domain.ParkingSession;
import com.sdt.smartparking.dto.StartSessionRequest;
import com.sdt.smartparking.service.ParkingSessionService;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/sessions")
public class ParkingSessionController {
    private final ParkingSessionService service;
    public ParkingSessionController(ParkingSessionService service){this.service=service;}
    @PostMapping public ParkingSession start(@RequestBody StartSessionRequest request){return service.start(request.reservationId());}
    @PostMapping("/{id}/end") public ParkingSession end(@PathVariable Long id){return service.end(id);}
}
