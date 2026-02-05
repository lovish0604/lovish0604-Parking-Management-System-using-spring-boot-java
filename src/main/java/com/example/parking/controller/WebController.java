package com.example.parking.controller;

import com.example.parking.service.ParkingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class WebController {
    private final ParkingService service;

    public WebController(ParkingService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @PostMapping("/park-web")
    public String parkWeb(@RequestParam String plate, 
                          @RequestParam(defaultValue="CAR") String type,
                          Model model) {
        String result = service.parkVehicle(plate, type);
        model.addAttribute("message", result);
        return "result";
    }

    @PostMapping("/exit-web")
    public String exitWeb(@RequestParam String plate, Model model) {
        String result = service.exitVehicle(plate);
        model.addAttribute("message", result);
        return "result";
    }
}
