package com.sdt.smartparking.controller;

import com.sdt.smartparking.builder.ParkingLocationBuilder;
import com.sdt.smartparking.domain.*;
import com.sdt.smartparking.dto.CreateLocationRequest;
import com.sdt.smartparking.pricing.*;
import com.sdt.smartparking.service.ParkingLocationService;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController @RequestMapping("/api/locations")
public class ParkingLocationController {
    private final ParkingLocationService service;
    public ParkingLocationController(ParkingLocationService service){this.service=service;}
    @PostMapping public ParkingLocation create(@RequestBody CreateLocationRequest request){
        PricingStrategy strategy="flat".equalsIgnoreCase(request.pricingType())?new FlatRatePricingStrategy(request.price()):new HourlyPricingStrategy(request.price());
        var builder=new ParkingLocationBuilder().withName(request.name()).withAddress(request.address()).withPricingStrategy(strategy);
        for(int i=0;i<request.spaceNumbers().size();i++) builder.addSpace(new ParkingSpace((long)i+1,request.spaceNumbers().get(i)));
        return service.create(builder);
    }
    @GetMapping("/{id}") public ParkingLocation find(@PathVariable Long id){return service.find(id);}
    @GetMapping("/{id}/spaces/available") public List<ParkingSpace> available(@PathVariable Long id){return service.find(id).getSpaces().stream().filter(s->s.getStatus()==ParkingSpaceStatus.AVAILABLE).toList();}
}
