package com.opd.management.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "consultations")
public class Consultation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "appointment_id", nullable = false, unique = true)
    private Appointment appointment;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @Column(name = "blood_pressure", nullable = false)
    private String bloodPressure;

    @Column(name = "body_temperature", nullable = false)
    private String bodyTemperature;

    @Column(nullable = false, length = 2000)
    private String notes;

    @Column(name = "consulted_at", nullable = false)
    private String consultedAt;

    public Consultation() {
    }

    public Consultation(Appointment appointment, Patient patient, String bloodPressure,
                        String bodyTemperature, String notes, String consultedAt) {
        this.appointment = appointment;
        this.patient = patient;
        this.bloodPressure = bloodPressure;
        this.bodyTemperature = bodyTemperature;
        this.notes = notes;
        this.consultedAt = consultedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Appointment getAppointment() {
        return appointment;
    }

    public void setAppointment(Appointment appointment) {
        this.appointment = appointment;
    }

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
    }

    public String getBloodPressure() {
        return bloodPressure;
    }

    public void setBloodPressure(String bloodPressure) {
        this.bloodPressure = bloodPressure;
    }

    public String getBodyTemperature() {
        return bodyTemperature;
    }

    public void setBodyTemperature(String bodyTemperature) {
        this.bodyTemperature = bodyTemperature;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getConsultedAt() {
        return consultedAt;
    }

    public void setConsultedAt(String consultedAt) {
        this.consultedAt = consultedAt;
    }
}
