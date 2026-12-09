package com.opd.management.dto;

public record DoctorDto(
        int id,
        String name,
        String specialty,
        String room
) {
}
