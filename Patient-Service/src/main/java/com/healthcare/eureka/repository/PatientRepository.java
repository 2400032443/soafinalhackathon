package com.healthcare.eureka.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.healthcare.eureka.entity.Patient;

public interface PatientRepository extends JpaRepository<Patient, Long> {

}