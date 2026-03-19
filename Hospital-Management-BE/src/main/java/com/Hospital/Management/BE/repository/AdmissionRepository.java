package com.Hospital.Management.BE.repository;

import com.Hospital.Management.BE.entity.AdmissionEntity;
import com.Hospital.Management.BE.entity.WardEntity;
import com.Hospital.Management.BE.entity.WardType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface AdmissionRepository extends JpaRepository<AdmissionEntity, Long> {

    @Query("SELECT a FROM AdmissionEntity a JOIN a.wardStays ws " +
            "WHERE ws.ward = :ward AND ws.roomNumber = :roomNumber AND a.active = true")
    List<AdmissionEntity> findByWardAndRoomNumber(@Param("ward") WardEntity ward,
                                                  @Param("roomNumber") String roomNumber);
}