package com.Hospital.Management.BE.service;

import com.Hospital.Management.BE.dto.*;
import com.Hospital.Management.BE.entity.*;
import com.Hospital.Management.BE.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class AdmissionService {

    private final AdmissionRepository admissionRepository;
    private final UserRepository userRepository;
    private final WardRepository wardRepository;
    private final WardStayRepository wardStayRepository;

    // Admit patient
    public AdmissionResponseDTO admitPatient(AdmissionRequestDTO dto) {

        UserEntity patient = userRepository.findById(dto.getPatientId())
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        WardEntity ward = wardRepository.findByWardTypeAndRoomNumber(dto.getWardType(), dto.getRoomNumber())
                .orElseThrow(() -> new RuntimeException("Ward not found"));

        if (ward.isFull()) throw new RuntimeException("No beds available");

        Set<String> occupiedBeds = ward.getOccupiedBedsSet();
        String bedNumber = ward.getBedNumbersSet().stream()
                .filter(b -> !occupiedBeds.contains(b))
                .findFirst()
                .orElseThrow();

        occupiedBeds.add(bedNumber);
        ward.setOccupiedBedsSet(occupiedBeds);
        wardRepository.save(ward);

        WardStayEntity stay = new WardStayEntity();
        stay.setWard(ward);
        stay.setPatient(patient);
        stay.setWardType(ward.getWardType());
        stay.setRoomNumber(ward.getRoomNumber());
        stay.setBedNumber(bedNumber);
        stay.setStartDate(LocalDateTime.now());

        AdmissionEntity admission = new AdmissionEntity();
        admission.setPatient(patient);
        admission.setAdmitDate(LocalDateTime.now());
        admission.setActive(true);
        admission.getWardStays().add(stay);

        stay.setAdmission(admission);

        admissionRepository.save(admission);
        wardStayRepository.save(stay);

        return mapToDTO(admission, "Patient admitted. Bed: " + bedNumber);
    }

    // =========================
    // GET ALL ADMISSIONS
    // =========================
    public List<AdmissionResponseDTO> getAllAdmissions() {
        List<AdmissionEntity> admissions = admissionRepository.findAll();
        List<AdmissionResponseDTO> dtos = new ArrayList<>();
        for (AdmissionEntity admission : admissions) {
            dtos.add(mapToDTO(admission, "Admission details"));
        }
        return dtos;
    }

    // =========================
    // GET ADMISSION BY ID
    // =========================
    public AdmissionResponseDTO getById(Long id) {
        AdmissionEntity admission = admissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Admission not found"));
        return mapToDTO(admission, "Admission details");
    }


    // Discharge patient
    public AdmissionResponseDTO dischargePatient(Long admissionId) {
        AdmissionEntity admission = admissionRepository.findById(admissionId)
                .orElseThrow(() -> new RuntimeException("Admission not found"));

        if (!admission.isActive()) throw new RuntimeException("Already discharged");

        admission.setActive(false);
        admission.setDischargeDate(LocalDateTime.now());
        admissionRepository.save(admission);

        for (WardStayEntity stay : admission.getWardStays()) {
            if (stay.getEndDate() == null) stay.setEndDate(LocalDateTime.now());
            wardStayRepository.save(stay);

            WardEntity ward = stay.getWard();
            if (ward != null) {
                Set<String> occupied = ward.getOccupiedBedsSet();
                occupied.remove(stay.getBedNumber());
                ward.setOccupiedBedsSet(occupied);
                wardRepository.save(ward);
            }
        }

        return mapToDTO(admission, "Patient discharged successfully");
    }

    private AdmissionResponseDTO mapToDTO(AdmissionEntity admission, String message) {
        AdmissionResponseDTO dto = new AdmissionResponseDTO();
        dto.setId(admission.getId());
        dto.setPatientId(admission.getPatient().getId());
        dto.setAdmitDate(admission.getAdmitDate());
        dto.setDischargeDate(admission.getDischargeDate());
        dto.setActive(admission.isActive());

        List<WardStayDTO> wardStays = new ArrayList<>();
        for (WardStayEntity stay : admission.getWardStays()) {
            WardStayDTO ws = new WardStayDTO();
            ws.setWardType(stay.getWardType());
            ws.setRoomNumber(stay.getRoomNumber());
            ws.setBedNumber(stay.getBedNumber());
            ws.setStartDate(stay.getStartDate());
            ws.setEndDate(stay.getEndDate());
            wardStays.add(ws);
        }
        dto.setWardStays(wardStays);
        dto.setMessage(message);

        return dto;
    }
}
