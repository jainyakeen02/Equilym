package com.opd.management.controller;

import com.opd.management.entity.Patient;
import com.opd.management.service.PatientService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @GetMapping
    public List<Patient> getPatients(@RequestParam(required = false) String search) {
        return patientService.getPatients(search);
    }

    @GetMapping("/{id}")
    public Patient getPatientById(@PathVariable Long id) {
        return patientService.getPatientById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Patient registerPatient(@Valid @RequestBody Patient patient) {
        return patientService.registerPatient(patient);
    }
}
