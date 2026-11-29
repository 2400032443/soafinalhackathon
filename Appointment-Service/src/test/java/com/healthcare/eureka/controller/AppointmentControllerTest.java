
package com.healthcare.eureka.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.healthcare.eureka.client.PatientClient;
import com.healthcare.eureka.entity.Appointment;
import com.healthcare.eureka.repository.AppointmentRepository;

@WebMvcTest(AppointmentController.class)
class AppointmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AppointmentRepository repository;

    @MockitoBean
    private PatientClient patientClient;

    @Test
    void testGetAllAppointments() throws Exception {
        when(repository.findAll()).thenReturn(java.util.List.of());

        mockMvc.perform(get("/appointments"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetAppointmentById() throws Exception {
        Appointment appointment = new Appointment();
        appointment.setId(13L);
        appointment.setPatientId(7L);
        appointment.setDoctorName("Dr. Kumar");
        appointment.setAppointmentDate(LocalDate.of(2026, 11, 30));
        appointment.setAppointmentTime(LocalTime.of(10, 30));
        appointment.setReason("General Checkup");
        appointment.setStatus("BOOKED");

        when(repository.findById(13L))
                .thenReturn(Optional.of(appointment));

        mockMvc.perform(get("/appointments/13"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.doctorName").value("Dr. Kumar"));
    }

    @Test
    void testGetAppointmentNotFound() throws Exception {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/appointments/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testCreateAppointment() throws Exception {
        Appointment appointment = new Appointment();
        appointment.setPatientId(7L);
        appointment.setDoctorName("Dr. Kumar");
        appointment.setAppointmentDate(LocalDate.of(2026, 11, 30));
        appointment.setAppointmentTime(LocalTime.of(10, 30));
        appointment.setReason("General Checkup");
        appointment.setStatus("BOOKED");

        when(patientClient.getPatientById(7L))
                .thenReturn(java.util.Map.of("id", 7));

        when(repository.save(any(Appointment.class)))
                .thenAnswer(invocation -> {
                    Appointment saved = invocation.getArgument(0);
                    saved.setId(13L);
                    return saved;
                });

        mockMvc.perform(post("/appointments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(appointment)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(13));
    }

    @Test
    void testDeleteAppointmentNotFound() throws Exception {
        when(repository.existsById(99L)).thenReturn(false);

        mockMvc.perform(delete("/appointments/99"))
                .andExpect(status().isNotFound());

        verify(repository, never()).deleteById(99L);
    }
}
