package com.opd.management.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class HomeController {

    @GetMapping("/")
    public Map<String, Object> status() {
        return Map.of(
                "status", "UP",
                "application", "City Hospital - Hospital Management System Backend",
                "frontendUrl", "http://localhost:4200",
                "endpoints", List.of(
                        "/api/patients",
                        "/api/doctors",
                        "/api/appointments",
                        "/api/consultations"
                )
        );
    }
}
