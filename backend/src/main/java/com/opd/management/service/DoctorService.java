package com.opd.management.service;

import com.opd.management.dto.DoctorDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DoctorService {

    private static final List<DoctorDto> DOCTORS = List.of(
            new DoctorDto(1, "Dr. Ananya Sharma", "General Medicine", "OPD Room 101"),
            new DoctorDto(2, "Dr. Rajesh Kulkarni", "Cardiology", "OPD Room 102"),
            new DoctorDto(3, "Dr. Meera Nair", "Pediatrics", "OPD Room 103"),
            new DoctorDto(4, "Dr. Vikram Patel", "Orthopedics", "OPD Room 104"),
            new DoctorDto(5, "Dr. Priya Iyer", "Dermatology", "OPD Room 105")
    );

    public List<DoctorDto> getAllDoctors() {
        return DOCTORS;
    }
}
