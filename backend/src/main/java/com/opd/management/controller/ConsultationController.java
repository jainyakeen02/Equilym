package com.opd.management.controller;

import com.opd.management.dto.ConsultationRequest;
import com.opd.management.entity.Consultation;
import com.opd.management.service.ConsultationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/consultations")
public class ConsultationController {

    private final ConsultationService consultationService;

    public ConsultationController(ConsultationService consultationService) {
        this.consultationService = consultationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Consultation saveConsultation(@Valid @RequestBody ConsultationRequest request) {
        return consultationService.saveConsultation(request);
    }

    @GetMapping
    public List<Consultation> getConsultationHistory(@RequestParam(required = false) Long patientId) {
        return consultationService.getConsultationHistory(patientId);
    }
}
