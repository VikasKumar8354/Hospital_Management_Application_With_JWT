package com.Hospital.Management.BE.repository;

import com.Hospital.Management.BE.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {

    boolean existsByEmail(String email);
    Optional<UserEntity> findByEmail(String email);

    List<UserEntity> findByUserRole(UserRole role);

    List<UserEntity> findByUserRoleAndStatus(UserRole userRole, UserStatus status);

    List<UserEntity> findByUserRoleAndStatusAndSpecialty(
            UserRole userRole,
            UserStatus status,
            String specialty
    );
}
