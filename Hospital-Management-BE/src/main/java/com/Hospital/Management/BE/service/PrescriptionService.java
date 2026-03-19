package com.Hospital.Management.BE.service;

import com.Hospital.Management.BE.dto.PrescriptionRequestDTO;
import com.Hospital.Management.BE.dto.PrescriptionResponseDTO;
import com.Hospital.Management.BE.entity.PrescriptionEntity;
import com.Hospital.Management.BE.globalExceptionHandler.ResourceNotFoundException;
import com.Hospital.Management.BE.repository.PrescriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;

    // ✅ Upload prescription with image
    public PrescriptionResponseDTO createPrescription(PrescriptionRequestDTO dto) throws IOException {

        if (dto.getFile() == null || dto.getFile().isEmpty()) {
            throw new IllegalArgumentException("Prescription file is required");
        }

        PrescriptionEntity entity = new PrescriptionEntity();
        entity.setPatientId(dto.getPatientId());
        entity.setDoctorId(getLoggedInDoctorId()); // Replace with JWT logic
        entity.setPrescribedDateTime(java.time.LocalDateTime.now());
        entity.setPrescriptionImage(dto.getFile().getBytes());

        PrescriptionEntity saved = prescriptionRepository.save(entity);

        return new PrescriptionResponseDTO(
                saved.getId(),
                saved.getPatientId(),
                dto.getFile().getOriginalFilename(),
                saved.getPrescribedDateTime(),
                "Prescription uploaded successfully"
        );
    }

    // ✅ Get prescriptions for logged-in doctor (optional filter by time)
    public List<PrescriptionResponseDTO> getDoctorPrescriptions(LocalTime time) {
        Long doctorId = getLoggedInDoctorId();
        List<PrescriptionEntity> allPrescriptions = prescriptionRepository.findAll();
        List<PrescriptionResponseDTO> result = new ArrayList<>();

        for (PrescriptionEntity p : allPrescriptions) {
            if (p.getDoctorId().equals(doctorId)) {
                if (time == null || p.getPrescribedDateTime().toLocalTime().equals(time)) {
                    result.add(new PrescriptionResponseDTO(
                            p.getId(),
                            p.getPatientId(),
                            "image",
                            p.getPrescribedDateTime(),
                            "Fetched successfully"
                    ));
                }
            }
        }
        return result;
    }

    // ✅ Get prescriptions for logged-in patient (optional filter by time)
    public List<PrescriptionResponseDTO> getPatientPrescriptions(LocalTime time) {
        Long patientId = getLoggedInPatientId();
        List<PrescriptionEntity> allPrescriptions = prescriptionRepository.findAll();
        List<PrescriptionResponseDTO> result = new ArrayList<>();

        for (PrescriptionEntity p : allPrescriptions) {
            if (p.getPatientId().equals(patientId)) {
                if (time == null || p.getPrescribedDateTime().toLocalTime().equals(time)) {
                    result.add(new PrescriptionResponseDTO(
                            p.getId(),
                            p.getPatientId(),
                            "image",
                            p.getPrescribedDateTime(),
                            "Fetched successfully"
                    ));
                }
            }
        }
        return result;
    }

    // ✅ Get prescription image by ID (access controlled)
    public byte[] getPrescriptionImage(Long prescriptionId) {
        PrescriptionEntity entity = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription not found with ID: " + prescriptionId));

        Long doctorId = getLoggedInDoctorId();
        Long patientId = getLoggedInPatientId();

        if (!entity.getDoctorId().equals(doctorId) && !entity.getPatientId().equals(patientId)) {
            throw new IllegalStateException("Access denied for prescription ID: " + prescriptionId);
        }

        return entity.getPrescriptionImage();
    }

    // Dummy method for logged-in doctor ID (replace with JWT logic)
    private Long getLoggedInDoctorId() {
        return 1L;
    }

    // Dummy method for logged-in patient ID (replace with JWT logic)
    private Long getLoggedInPatientId() {
        return 2L;
    }
}
