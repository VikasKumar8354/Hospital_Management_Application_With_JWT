package com.Hospital.Management.BE.controller;

import com.Hospital.Management.BE.dto.AdmissionRequestDTO;
import com.Hospital.Management.BE.dto.AdmissionResponseDTO;
import com.Hospital.Management.BE.service.AdmissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admissions")
@RequiredArgsConstructor
public class AdmissionController {

    private final AdmissionService admissionService;

    // =========================
    // GET ALL ADMISSIONS
    // =========================
    @PreAuthorize("hasAnyRole('ADMIN','MINI_ADMIN','DOCTOR','STAFF')")
    @GetMapping
    public ResponseEntity<List<AdmissionResponseDTO>> getAllAdmissions() {
        List<AdmissionResponseDTO> admissions = admissionService.getAllAdmissions();
        return ResponseEntity.ok(admissions);
    }

    // =========================
    // GET ADMISSION BY ID
    // =========================
    @PreAuthorize("hasAnyRole('ADMIN','MINI_ADMIN','DOCTOR','STAFF')")
    @GetMapping("/{id}")
    public ResponseEntity<AdmissionResponseDTO> getAdmissionById(@PathVariable Long id) {
        AdmissionResponseDTO admission = admissionService.getById(id);
        return ResponseEntity.ok(admission);
    }

    // =========================
    // ADMIT PATIENT
    // =========================
    @PreAuthorize("hasAnyRole('ADMIN','MINI_ADMIN','STAFF')")
    @PostMapping("/admit")
    public ResponseEntity<AdmissionResponseDTO> admitPatient(@RequestBody AdmissionRequestDTO dto) {
        AdmissionResponseDTO response = admissionService.admitPatient(dto);
        return ResponseEntity.ok(response);
    }

    // =========================
    // DISCHARGE PATIENT
    // =========================
    @PreAuthorize("hasAnyRole('ADMIN','MINI_ADMIN','STAFF')")
    @PostMapping("/discharge/{id}")
    public ResponseEntity<AdmissionResponseDTO> dischargePatient(@PathVariable Long id) {
        AdmissionResponseDTO response = admissionService.dischargePatient(id);
        return ResponseEntity.ok(response);
    }
}
