package com.Hospital.Management.BE.service;

import com.Hospital.Management.BE.dto.DoctorResponseDTO;
import com.Hospital.Management.BE.globalExceptionHandler.ResourceNotFoundException;
import com.Hospital.Management.BE.entity.UserEntity;
import com.Hospital.Management.BE.entity.UserRole;
import com.Hospital.Management.BE.entity.UserStatus;
import com.Hospital.Management.BE.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.ArrayList;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    // =========================
    // READ USERS
    // =========================

    public List<UserEntity> getAllUsers() {
        return userRepository.findAll();
    }

    public UserEntity getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    // =========================
    // DOCTOR METHODS
    // =========================

    public List<DoctorResponseDTO> getAllDoctors() {
        List<UserEntity> doctors = userRepository.findByUserRole(UserRole.DOCTOR);
        List<DoctorResponseDTO> dtoList = new ArrayList<>();

        for (UserEntity doctor : doctors) {
            dtoList.add(mapToDoctorDTO(doctor));
        }

        return dtoList;
    }

    public DoctorResponseDTO getDoctorById(Long id) {
        UserEntity doctor = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));

        if (doctor.getUserRole() != UserRole.DOCTOR) {
            throw new IllegalArgumentException("User is not a doctor");
        }

        return mapToDoctorDTO(doctor);
    }

    public List<DoctorResponseDTO> getApprovedDoctorsBySpecialty(String specialty) {
        List<UserEntity> doctors = userRepository
                .findByUserRoleAndStatusAndSpecialty(UserRole.DOCTOR, UserStatus.APPROVED, specialty);

        List<DoctorResponseDTO> dtoList = new ArrayList<>();
        for (UserEntity doctor : doctors) {
            dtoList.add(mapToDoctorDTO(doctor));
        }

        return dtoList;
    }

    private DoctorResponseDTO mapToDoctorDTO(UserEntity doctor) {
        Set<String> availableDaysNames = new HashSet<>();
        if (doctor.getAvailableDays() != null) {
            for (Enum day : doctor.getAvailableDays()) {
                availableDaysNames.add(day.name());
            }
        }

        return new DoctorResponseDTO(
                doctor.getId(),
                doctor.getName(),
                doctor.getSpecialty(),
                doctor.getFee(),
                doctor.getQualification(),
                doctor.getExperienceYears(),
                availableDaysNames,
                doctor.getStartTime(),
                doctor.getEndTime()
        );
    }

    // =========================
    // PATIENT METHODS
    // =========================

    public List<UserEntity> getAllPatients() {
        return userRepository.findByUserRole(UserRole.PATIENT);
    }

    public UserEntity getPatientById(Long id) {
        UserEntity user = getById(id);
        if (user.getUserRole() != UserRole.PATIENT) {
            throw new IllegalArgumentException("User is not a patient");
        }
        return user;
    }

}
