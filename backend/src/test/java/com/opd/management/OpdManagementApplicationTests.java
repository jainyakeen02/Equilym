package com.opd.management;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:sqlite:target/test-opd.db?foreign_keys=on",
        "spring.datasource.hikari.maximum-pool-size=1"
})
class OpdManagementApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contextLoadsAndSeededPatientsExist() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("UP")));

        mockMvc.perform(get("/api/nonexistent"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("Endpoint not found")));

        mockMvc.perform(get("/api/patients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(4))));
    }

    @Test
    void invalidDateOrMalformedJsonReturnsStructuredError() throws Exception {
        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "patientId": 1,
                                  "doctorName": "Dr. Ananya Sharma",
                                  "doctorSpecialty": "General Medicine",
                                  "appointmentDate": "2026-02-30",
                                  "appointmentTime": "10:00"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Invalid appointment date")));

        mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{bad"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", not(emptyString())));

        mockMvc.perform(get("/api/patients/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Invalid value")));
    }

    @Test
    void fullOpdWorkflowPersistsCorrectly() throws Exception {
        String today = LocalDate.now().toString();

        String patientJson = mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Test Patient",
                                  "gender": "Female",
                                  "age": 31,
                                  "phone": "9000011111"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andReturn().getResponse().getContentAsString();

        String patientId = patientJson.replaceAll(".*\"id\":(\\d+).*", "$1");

        String apptJson = mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "patientId": %s,
                                  "doctorName": "Dr. Meera Nair",
                                  "doctorSpecialty": "Pediatrics",
                                  "appointmentDate": "%s",
                                  "appointmentTime": "16:15"
                                }
                                """.formatted(patientId, today)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("Booked")))
                .andReturn().getResponse().getContentAsString();

        String apptId = apptJson.replaceAll(".*\"id\":(\\d+).*", "$1");

        mockMvc.perform(post("/api/consultations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "appointmentId": %s,
                                  "bloodPressure": "115/75 mmHg",
                                  "bodyTemperature": "98.2 F",
                                  "notes": "Vitals normal."
                                }
                                """.formatted(apptId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.appointment.status", is("Completed")));

        mockMvc.perform(get("/api/consultations").param("patientId", patientId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].bloodPressure", is("115/75 mmHg")));
    }
}
