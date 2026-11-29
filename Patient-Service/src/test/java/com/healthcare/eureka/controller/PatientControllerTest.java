
package com.healthcare.eureka.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.http.ResponseEntity;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.healthcare.eureka.entity.Patient;
import com.healthcare.eureka.repository.PatientRepository;

import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class PatientControllerTest {

    @Mock
    private PatientRepository repository;

    @InjectMocks
    private PatientController controller;

    @Test
    void testCreatePatient() {
        Patient patient = new Patient();

        when(repository.save(patient)).thenReturn(patient);

        Patient result = controller.createPatient(patient);

        assertThat(result).isSameAs(patient);
        verify(repository).save(patient);
    }

    @Test
    void testGetAllPatients() {
        Patient p1 = new Patient();
        Patient p2 = new Patient();

        List<Patient> patients = Arrays.asList(p1, p2);

        when(repository.findAll()).thenReturn(patients);

        List<Patient> result = controller.getAllPatients();

        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(p1, p2);
    }

    @Test
    void testGetPatient() {
        Patient patient = new Patient();
        patient.setId(1L);
        patient.setName("Priya");

        when(repository.findById(1L))
                .thenReturn(Optional.of(patient));

        ResponseEntity<Patient> response = controller.getPatient(1L);

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).isSameAs(patient);
        assertThat(response.getBody().getName()).isEqualTo("Priya");
    }

    @Test
    void testGetPatientNotFound() {
        when(repository.findById(10L))
                .thenReturn(Optional.empty());

        ResponseEntity<Patient> response = controller.getPatient(10L);

        assertThat(response.getStatusCode().value()).isEqualTo(404);
        assertThat(response.getBody()).isNull();
    }

    @Test
    void testUpdatePatient() {
        Patient existing = mock(Patient.class);
        Patient updated = mock(Patient.class);

        when(repository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(repository.save(existing))
                .thenReturn(existing);

        Patient result = controller.updatePatient(1L, updated);

        assertThat(result).isSameAs(existing);

        verify(existing).setName(updated.getName());
        verify(existing).setAge(updated.getAge());
        verify(existing).setGender(updated.getGender());
        verify(existing).setPhone(updated.getPhone());
        verify(existing).setEmail(updated.getEmail());

        verify(repository).save(existing);
    }

    @Test
    void testUpdatePatientNotFound() {
        Patient updated = new Patient();

        when(repository.findById(10L))
                .thenReturn(Optional.empty());

        Patient result = controller.updatePatient(10L, updated);

        assertThat(result).isNull();
        verify(repository, never()).save(any());
    }

    @Test
    void testDeletePatient() {
        String result = controller.deletePatient(1L);

        assertThat(result)
                .isEqualTo("Patient deleted successfully");

        verify(repository).deleteById(1L);
    }
}
