package com.Hospital.Management.BE.controller;

import com.Hospital.Management.BE.dto.PrescriptionResponseDTO;
import com.Hospital.Management.BE.dto.PrescriptionRequestDTO;
import com.Hospital.Management.BE.service.PrescriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/prescriptions")
@RequiredArgsConstructor
public class PrescriptionController {

    private final PrescriptionService service;

    // ✅ Upload prescription (doctor uploads for a patient)
    @PostMapping("/upload")
    public PrescriptionResponseDTO uploadPrescription(
            @RequestParam("patientId") Long patientId,
            @RequestParam("file") MultipartFile file
    ) throws IOException {
        PrescriptionRequestDTO dto = new PrescriptionRequestDTO();
        dto.setPatientId(patientId);
        dto.setFile(file);

        return service.createPrescription(dto);
    }

    // ✅ Get prescriptions for logged-in doctor (optional filter by time)
    @GetMapping("/doctor")
    public List<PrescriptionResponseDTO> getDoctorPrescriptions(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime time
    ) {
        return service.getDoctorPrescriptions(time);
    }

    // ✅ Get prescriptions for logged-in patient (optional filter by time)
    @GetMapping("/patient")
    public List<PrescriptionResponseDTO> getPatientPrescriptions(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime time
    ) {
        return service.getPatientPrescriptions(time);
    }

    // ✅ View prescription image by ID (access controlled in service)
    @GetMapping("/{id}/image")
    public ResponseEntity<byte[]> viewPrescriptionImage(@PathVariable Long id) {
        byte[] image = service.getPrescriptionImage(id);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=prescription.jpg")
                .contentType(MediaType.IMAGE_JPEG) // can improve later to detect dynamic type
                .body(image);
    }
}
