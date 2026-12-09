package com.opd.management.service;

import com.opd.management.entity.Patient;
import com.opd.management.repository.PatientRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class PatientService {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public List<Patient> getPatients(String search) {
        if (search == null || search.trim().isEmpty()) {
            return patientRepository.findAllByOrderByIdDesc();
        }
        String query = search.trim();
        return patientRepository.findByNameContainingIgnoreCaseOrPhoneContainingIgnoreCaseOrderByIdDesc(query, query);
    }

    public Patient getPatientById(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found with ID: " + id));
    }

    public Patient registerPatient(Patient patient) {
        patient.setId(null);
        patient.setName(patient.getName().trim());
        patient.setPhone(patient.getPhone().trim());
        patient.setCreatedAt(LocalDateTime.now().format(FORMATTER));
        return patientRepository.save(patient);
    }
}
