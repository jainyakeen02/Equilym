package com.opd.management.repository;

import com.opd.management.entity.Consultation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConsultationRepository extends JpaRepository<Consultation, Long> {

    List<Consultation> findAllByOrderByIdDesc();

    List<Consultation> findByPatientIdOrderByIdDesc(Long patientId);

    boolean existsByAppointmentId(Long appointmentId);
}
