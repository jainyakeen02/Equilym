package com.opd.management.service;

import com.opd.management.dto.ConsultationRequest;
import com.opd.management.entity.Appointment;
import com.opd.management.entity.Consultation;
import com.opd.management.repository.ConsultationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ConsultationService {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final ConsultationRepository consultationRepository;
    private final AppointmentService appointmentService;

    public ConsultationService(ConsultationRepository consultationRepository,
                               AppointmentService appointmentService) {
        this.consultationRepository = consultationRepository;
        this.appointmentService = appointmentService;
    }

    @Transactional
    public Consultation saveConsultation(ConsultationRequest request) {
        Appointment appointment = appointmentService.getAppointmentById(request.getAppointmentId());

        if ("Completed".equalsIgnoreCase(appointment.getStatus())
                || consultationRepository.existsByAppointmentId(appointment.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Consultation has already been completed for this appointment");
        }

        Consultation consultation = new Consultation();
        consultation.setAppointment(appointment);
        consultation.setPatient(appointment.getPatient());
        consultation.setBloodPressure(request.getBloodPressure().trim());
        consultation.setBodyTemperature(request.getBodyTemperature().trim());
        consultation.setNotes(request.getNotes().trim());
        consultation.setConsultedAt(LocalDateTime.now().format(FORMATTER));

        appointmentService.markAsCompleted(appointment);
        return consultationRepository.save(consultation);
    }

    public List<Consultation> getConsultationHistory(Long patientId) {
        if (patientId == null) {
            return consultationRepository.findAllByOrderByIdDesc();
        }
        return consultationRepository.findByPatientIdOrderByIdDesc(patientId);
    }
}
