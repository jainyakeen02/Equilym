package com.opd.management.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ConsultationRequest {

    @NotNull(message = "Appointment selection is required")
    private Long appointmentId;

    @NotBlank(message = "Blood pressure is required")
    @Size(max = 30, message = "Blood pressure value is too long")
    private String bloodPressure;

    @NotBlank(message = "Body temperature is required")
    @Size(max = 30, message = "Body temperature value is too long")
    private String bodyTemperature;

    @NotBlank(message = "Consultation notes are required")
    @Size(min = 3, max = 2000, message = "Consultation notes must be between 3 and 2000 characters")
    private String notes;

    public Long getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(Long appointmentId) {
        this.appointmentId = appointmentId;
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
}
