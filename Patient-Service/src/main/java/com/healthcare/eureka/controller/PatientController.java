package com.healthcare.eureka.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.healthcare.eureka.entity.Patient;
import com.healthcare.eureka.repository.PatientRepository;
import org.springframework.http.ResponseEntity;
@RestController
@RequestMapping("/patients")
public class PatientController {

    private final PatientRepository repository;

    public PatientController(PatientRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public Patient createPatient(@RequestBody Patient patient) {
        return repository.save(patient);
    }

    @GetMapping
    public List<Patient> getAllPatients() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Patient> getPatient(@PathVariable Long id) {

        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public Patient updatePatient(
            @PathVariable Long id,
            @RequestBody Patient patient) {

        Patient existing = repository.findById(id).orElse(null);

        if (existing != null) {
            existing.setName(patient.getName());
            existing.setAge(patient.getAge());
            existing.setGender(patient.getGender());
            existing.setPhone(patient.getPhone());
            existing.setEmail(patient.getEmail());

            return repository.save(existing);
        }

        return null;
    }

    @DeleteMapping("/{id}")
    public String deletePatient(@PathVariable Long id) {

        repository.deleteById(id);

        return "Patient deleted successfully";
    }
    @GetMapping("/test")
    public String test() {
        return "Patient Controller is working!";
    }
}