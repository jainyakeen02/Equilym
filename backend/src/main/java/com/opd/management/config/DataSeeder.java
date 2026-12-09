package com.opd.management.config;

import com.opd.management.entity.Appointment;
import com.opd.management.entity.Consultation;
import com.opd.management.entity.Patient;
import com.opd.management.repository.AppointmentRepository;
import com.opd.management.repository.ConsultationRepository;
import com.opd.management.repository.PatientRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class DataSeeder implements CommandLineRunner {

    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;
    private final ConsultationRepository consultationRepository;

    public DataSeeder(PatientRepository patientRepository,
                      AppointmentRepository appointmentRepository,
                      ConsultationRepository consultationRepository) {
        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
        this.consultationRepository = consultationRepository;
    }

    @Override
    public void run(String... args) {
        if (patientRepository.count() > 0) {
            return;
        }

        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        String today = LocalDate.now().toString();

        Patient p1 = patientRepository.save(new Patient("Aarav Mehta", "Male", 34, "9876543210", now));
        Patient p2 = patientRepository.save(new Patient("Sneha Verma", "Female", 28, "9123456780", now));
        Patient p3 = patientRepository.save(new Patient("Rohan Deshmukh", "Male", 46, "9988776655", now));
        Patient p4 = patientRepository.save(new Patient("Kavita Nair", "Female", 61, "9811223344", now));

        Appointment a1 = appointmentRepository.save(new Appointment(
                p1, "Dr. Ananya Sharma", "General Medicine", today, "10:00", "Completed"
        ));
        appointmentRepository.save(new Appointment(
                p2, "Dr. Priya Iyer", "Dermatology", today, "11:15", "Booked"
        ));
        appointmentRepository.save(new Appointment(
                p3, "Dr. Rajesh Kulkarni", "Cardiology", today, "14:30", "Booked"
        ));
        appointmentRepository.save(new Appointment(
                p4, "Dr. Vikram Patel", "Orthopedics", today, "16:00", "Booked"
        ));

        consultationRepository.save(new Consultation(
                a1,
                p1,
                "120/80 mmHg",
                "98.6 °F",
                "Mild seasonal cold and throat irritation. Advised warm salt-water gargles, hydration, and 3 days rest.",
                now
        ));
    }
}
