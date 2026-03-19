package com.Hospital.Management.BE.repository;

import com.Hospital.Management.BE.entity.BillEntity;
import com.Hospital.Management.BE.entity.BillStatus;
import com.Hospital.Management.BE.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BillRepository extends JpaRepository<BillEntity, Long> {

    // ✅ Optional: Find all bills of a patient
    List<BillEntity> findByPatient(UserEntity patient);

    // Optional: Find bills by status
     List<BillEntity> findByStatus(BillStatus status);
}
