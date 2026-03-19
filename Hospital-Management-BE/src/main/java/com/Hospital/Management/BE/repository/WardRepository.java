package com.Hospital.Management.BE.repository;

import com.Hospital.Management.BE.entity.UserEntity;
import com.Hospital.Management.BE.entity.WardEntity;
import com.Hospital.Management.BE.entity.WardType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WardRepository extends JpaRepository<WardEntity, Long> {


    // ✅ Find a ward by room number (for unique room validation)
    Optional<WardEntity> findByRoomNumber(String roomNumber);

    @Query("""
        SELECT ws.patient
        FROM WardStayEntity ws
        WHERE ws.wardType = :wardType
          AND ws.admission.active = true
    """)
    List<UserEntity> findActivePatientsByWardType(@Param("wardType") WardType wardType);

    // ✅ Optional: find by room number and ward type
    Optional<WardEntity> findByWardTypeAndRoomNumber(WardType wardType, String roomNumber);
}
