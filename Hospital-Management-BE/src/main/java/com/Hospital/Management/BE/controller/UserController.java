package com.Hospital.Management.BE.controller;

import com.Hospital.Management.BE.dto.DoctorResponseDTO;
import com.Hospital.Management.BE.entity.UserEntity;
import com.Hospital.Management.BE.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    // =========================
    // ALL USERS
    // =========================


    @GetMapping("/getAll")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserEntity> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/getById/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserEntity getUserById(@PathVariable Long id) {
        return userService.getById(id);
    }

    // =========================
    // DOCTOR APIs
    // =========================

    @GetMapping("/doctors")
    public List<DoctorResponseDTO> getAllDoctors() {
        return userService.getAllDoctors();
    }

    @GetMapping("/doctors/{id}")
    public DoctorResponseDTO getDoctorById(@PathVariable Long id) {
        return userService.getDoctorById(id);
    }

    @GetMapping("/doctors/approved")
    public List<DoctorResponseDTO> getApprovedDoctorsBySpecialty(
            @RequestParam String specialty
    ) {
        return userService.getApprovedDoctorsBySpecialty(specialty);
    }

    // =========================
    // PATIENT APIs
    // =========================

    @GetMapping("/patients")
    @PreAuthorize("hasAnyRole('DOCTOR','MINI_ADMIN','ADMIN')")
    public List<UserEntity> getAllPatients() {
        return userService.getAllPatients();
    }

    @GetMapping("/patients/{id}")
    @PreAuthorize("hasAnyRole('DOCTOR','MINI_ADMIN','ADMIN')")
    public UserEntity getPatientById(@PathVariable Long id) {
        return userService.getPatientById(id);
    }

}
