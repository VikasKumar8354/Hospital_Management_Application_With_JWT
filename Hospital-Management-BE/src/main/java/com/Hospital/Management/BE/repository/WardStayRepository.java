package com.Hospital.Management.BE.repository;

import com.Hospital.Management.BE.entity.WardStayEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WardStayRepository extends JpaRepository<WardStayEntity, Long> {

}