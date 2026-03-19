package com.Hospital.Management.BE.repository;

import com.Hospital.Management.BE.entity.PrescriptionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface PrescriptionRepository extends JpaRepository<PrescriptionEntity, Long> {

    List<PrescriptionEntity> findByPrescribedDateTimeBetween(
            LocalDateTime start,
            LocalDateTime end
    );

    List<PrescriptionEntity> findByPatientIdAndPrescribedDateTimeBetween(
            Long patientId,
            LocalDateTime start,
            LocalDateTime end
    );
}