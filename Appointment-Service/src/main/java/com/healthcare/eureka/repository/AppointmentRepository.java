
package com.healthcare.eureka.repository;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.data.jpa.repository.JpaRepository;

import com.healthcare.eureka.entity.Appointment;

public interface AppointmentRepository
        extends JpaRepository<Appointment, Long> {

    // Check whether a doctor already has an active appointment
    // at the requested date and time
    boolean existsByDoctorNameIgnoreCaseAndAppointmentDateAndAppointmentTimeAndStatusNotIgnoreCase(
            String doctorName,
            LocalDate appointmentDate,
            LocalTime appointmentTime,
            String status);

    // Check for conflicts while updating an existing appointment
    boolean existsByDoctorNameIgnoreCaseAndAppointmentDateAndAppointmentTimeAndStatusNotIgnoreCaseAndIdNot(
            String doctorName,
            LocalDate appointmentDate,
            LocalTime appointmentTime,
            String status,
            Long id);
}
