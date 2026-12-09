package com.opd.management.service;

import com.opd.management.dto.AppointmentRequest;
import com.opd.management.entity.Appointment;
import com.opd.management.entity.Patient;
import com.opd.management.repository.AppointmentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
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
            String trimmedDate = date.trim();
            String targetDate = "today".equalsIgnoreCase(trimmedDate)
                    ? LocalDate.now().toString()
                    : parseValidDate(trimmedDate).toString();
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
        LocalDate validDate = parseValidDate(request.getAppointmentDate().trim());
        LocalTime validTime = parseValidTime(request.getAppointmentTime().trim());
        Patient patient = patientService.getPatientById(request.getPatientId());

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctorName(request.getDoctorName().trim());
        appointment.setDoctorSpecialty(request.getDoctorSpecialty().trim());
        appointment.setAppointmentDate(validDate.toString());
        appointment.setAppointmentTime(String.format("%02d:%02d", validTime.getHour(), validTime.getMinute()));
        appointment.setStatus("Booked");

        return appointmentRepository.save(appointment);
    }

    public Appointment markAsCompleted(Appointment appointment) {
        appointment.setStatus("Completed");
        return appointmentRepository.save(appointment);
    }

    private LocalDate parseValidDate(String dateText) {
        try {
            return LocalDate.parse(dateText);
        } catch (DateTimeParseException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Invalid appointment date. Please provide a valid YYYY-MM-DD calendar date.");
        }
    }

    private LocalTime parseValidTime(String timeText) {
        try {
            return LocalTime.parse(timeText);
        } catch (DateTimeParseException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Invalid appointment time. Please provide a valid HH:mm time.");
        }
    }
}
