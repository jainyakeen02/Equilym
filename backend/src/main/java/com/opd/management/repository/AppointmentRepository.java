package com.opd.management.repository;

import com.opd.management.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByAppointmentDateOrderByAppointmentTimeAsc(String appointmentDate);

    List<Appointment> findByStatusOrderByAppointmentDateAscAppointmentTimeAsc(String status);

    List<Appointment> findAllByOrderByAppointmentDateDescAppointmentTimeAsc();
}
