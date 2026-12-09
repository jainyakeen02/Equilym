package com.opd.management.service;

import com.opd.management.dto.AppointmentRequest;
import com.opd.management.entity.Appointment;
import com.opd.management.entity.Patient;
import com.opd.management.repository.AppointmentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientService patientService;

    public AppointmentService(AppointmentRepository appointmentRepository, PatientService patientService) {
        this.appointmentRepository = appointmentRepository;
        this.patientService = patientService;
    }

    public List<Appointment> getAppointments(String date, String status) {
        if (date != null && !date.isBlank()) {
            String targetDate = "today".equalsIgnoreCase(date.trim())
                    ? LocalDate.now().toString()
                    : date.trim();
            return appointmentRepository.findByAppointmentDateOrderByAppointmentTimeAsc(targetDate);
        }
        if (status != null && !status.isBlank()) {
            return appointmentRepository.findByStatusOrderByAppointmentDateAscAppointmentTimeAsc(status.trim());
        }
        return appointmentRepository.findAllByOrderByAppointmentDateDescAppointmentTimeAsc();
    }

    public Appointment getAppointmentById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found with ID: " + id));
    }

    public Appointment bookAppointment(AppointmentRequest request) {
        Patient patient = patientService.getPatientById(request.getPatientId());

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctorName(request.getDoctorName().trim());
        appointment.setDoctorSpecialty(request.getDoctorSpecialty().trim());
        appointment.setAppointmentDate(request.getAppointmentDate().trim());
        appointment.setAppointmentTime(request.getAppointmentTime().trim());
        appointment.setStatus("Booked");

        return appointmentRepository.save(appointment);
    }

    public Appointment markAsCompleted(Appointment appointment) {
        appointment.setStatus("Completed");
        return appointmentRepository.save(appointment);
    }
}
