package com.example.parking.controller;

import com.example.parking.service.ParkingService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ParkingController {
    private final ParkingService service;

    public ParkingController(ParkingService service) {
        this.service = service;
    }

    @PostMapping("/park")
    public String park(@RequestParam String plate, @RequestParam(defaultValue="CAR") String type) {
        return service.parkVehicle(plate, type);
    }

    @PostMapping("/exit")
    public String exit(@RequestParam String plate) {
        return service.exitVehicle(plate);
    }

    @GetMapping("/status")
public Object status() {
    // service se currently active parking transactions fetch karo
    return service.getCurrentStatus();
}

}
