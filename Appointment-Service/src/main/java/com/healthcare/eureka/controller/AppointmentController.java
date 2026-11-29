
package com.healthcare.eureka.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;

import com.healthcare.eureka.client.PatientClient;
import com.healthcare.eureka.entity.Appointment;
import com.healthcare.eureka.repository.AppointmentRepository;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentRepository repository;
    private final PatientClient patientClient;

    public AppointmentController(
            AppointmentRepository repository,
            PatientClient patientClient) {
        this.repository = repository;
        this.patientClient = patientClient;
    }

    // Create appointment
    @PostMapping
    public ResponseEntity<?> createAppointment(
            @RequestBody Appointment appointment) {

        try {
            Map patient =
                    patientClient.getPatientById(appointment.getPatientId());

            if (patient == null) {
                return ResponseEntity.status(404)
                        .body("Patient not found.");
            }

            if (appointment.getStatus() == null ||
                    appointment.getStatus().isBlank()) {
                appointment.setStatus("BOOKED");
            }

            boolean conflict =
                    repository
                    .existsByDoctorNameIgnoreCaseAndAppointmentDateAndAppointmentTimeAndStatusNotIgnoreCase(
                            appointment.getDoctorName(),
                            appointment.getAppointmentDate(),
                            appointment.getAppointmentTime(),
                            "CANCELLED");

            System.out.println("APPOINTMENT CONFLICT CHECK: " + conflict);

            if (conflict) {
                return ResponseEntity.status(409)
                        .body("Doctor already has an appointment at this date and time.");
            }

            return ResponseEntity.ok(repository.save(appointment));

        } catch (HttpClientErrorException.NotFound ex) {
            return ResponseEntity.status(404)
                    .body("Patient not found. Appointment cannot be created.");
        }
    }

    // Get all appointments
    @GetMapping
    public List<Appointment> getAllAppointments() {
        return repository.findAll();
    }

    // Get appointment by ID
    @GetMapping("/{id}")
    public ResponseEntity<Appointment> getAppointment(
            @PathVariable Long id) {

        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Update appointment
    @PutMapping("/{id}")
    public ResponseEntity<?> updateAppointment(
            @PathVariable Long id,
            @RequestBody Appointment appointment) {

        Appointment existing =
                repository.findById(id).orElse(null);

        if (existing == null) {
            return ResponseEntity.notFound().build();
        }

        try {
            patientClient.getPatientById(appointment.getPatientId());

            if (appointment.getStatus() == null ||
                    appointment.getStatus().isBlank()) {
                appointment.setStatus(existing.getStatus());
            }

            boolean conflict =
                    repository
                    .existsByDoctorNameIgnoreCaseAndAppointmentDateAndAppointmentTimeAndStatusNotIgnoreCaseAndIdNot(
                            appointment.getDoctorName(),
                            appointment.getAppointmentDate(),
                            appointment.getAppointmentTime(),
                            "CANCELLED",
                            id);

            System.out.println("UPDATE CONFLICT CHECK: " + conflict);

            if (conflict) {
                return ResponseEntity.status(409)
                        .body("Doctor already has an appointment at this date and time.");
            }

            existing.setPatientId(appointment.getPatientId());
            existing.setDoctorName(appointment.getDoctorName());
            existing.setAppointmentDate(appointment.getAppointmentDate());
            existing.setAppointmentTime(appointment.getAppointmentTime());
            existing.setReason(appointment.getReason());
            existing.setStatus(appointment.getStatus());

            return ResponseEntity.ok(repository.save(existing));

        } catch (HttpClientErrorException.NotFound ex) {
            return ResponseEntity.status(404)
                    .body("Patient not found. Appointment cannot be updated.");
        }
    }

    // Delete appointment
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAppointment(
            @PathVariable Long id) {

        if (!repository.existsById(id)) {
            return ResponseEntity.status(404)
                    .body("Appointment not found");
        }

        repository.deleteById(id);

        return ResponseEntity.ok("Appointment deleted successfully");
    }
}
