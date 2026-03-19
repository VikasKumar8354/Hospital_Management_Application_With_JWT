package com.Hospital.Management.BE.repository;

import com.Hospital.Management.BE.entity.AppointmentEntity;
import com.Hospital.Management.BE.entity.AppointmentStatus;
import com.Hospital.Management.BE.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;


@Repository
public interface AppointmentRepository extends JpaRepository<AppointmentEntity, Long> {

    boolean existsByDoctorAndAppointmentDateAndStatusAndStartTimeLessThanAndEndTimeGreaterThan(
            UserEntity doctor,
            LocalDate appointmentDate,
            AppointmentStatus status,
            LocalTime endTime,
            LocalTime startTime
    );


    // 🔹 Optional but useful queries

    // All appointments of a doctor
    List<AppointmentEntity> findByDoctor(UserEntity doctor);

    // All appointments of a patient
    List<AppointmentEntity> findByPatient(UserEntity patient);

    // Appointments by date
    List<AppointmentEntity> findByAppointmentDate(LocalDate appointmentDate);

    // Doctor schedule for a specific day
    List<AppointmentEntity> findByDoctorAndAppointmentDate(
            UserEntity doctor,
            LocalDate appointmentDate
    );
}

