package com.Hospital.Management.BE.controller;

import com.Hospital.Management.BE.entity.UserEntity;
import com.Hospital.Management.BE.service.AdminDoctorApprovalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminDoctorApprovalService approvalService;

    /**
     * Get all pending doctors
     */
    @GetMapping("/pending")
    public ResponseEntity<List<UserEntity>> getPendingDoctors() {
        List<UserEntity> doctors = approvalService.getPendingDoctors();
        return ResponseEntity.ok(doctors);
    }

    /**
     * Approve a doctor
     */
    @PutMapping("/approve/{doctorId}")
    public ResponseEntity<String> approveDoctor(@PathVariable Long doctorId) {
        String message = approvalService.approveDoctor(doctorId);
        return ResponseEntity.ok(message);
    }

    /**
     * Reject a doctor
     */
    @PutMapping("/doctors/{id}/reject")
    public ResponseEntity<Map<String, String>> rejectDoctor(@PathVariable Long id) {

        approvalService.rejectDoctor(id);

        return ResponseEntity.ok(
                Map.of("message", "Doctor rejected successfully")
        );
    }
}