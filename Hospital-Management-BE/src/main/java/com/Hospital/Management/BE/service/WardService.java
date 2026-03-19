package com.Hospital.Management.BE.service;

import com.Hospital.Management.BE.dto.WardDTO;
import com.Hospital.Management.BE.dto.WardResponseDTO;
import com.Hospital.Management.BE.entity.WardEntity;
import com.Hospital.Management.BE.entity.WardType;
import com.Hospital.Management.BE.globalExceptionHandler.ResourceNotFoundException;
import com.Hospital.Management.BE.repository.WardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class WardService {

    private final WardRepository wardRepository;

    // ✅ CREATE WARD
    public WardResponseDTO createWard(WardDTO dto) {
        // Check if room number already exists
        wardRepository.findByRoomNumber(dto.getRoomNumber())
                .ifPresent(w -> {
                    throw new IllegalArgumentException(
                            "Room already exists: " + dto.getRoomNumber()
                    );
                });

        // Create new WardEntity
        WardEntity ward = new WardEntity();
        ward.setWardType(dto.getWardType());
        ward.setRoomNumber(dto.getRoomNumber());
        ward.setDescription(dto.getDescription());

        List<String> beds;
        if (dto.getBedNumbers() != null && !dto.getBedNumbers().isEmpty()) {
            beds = dto.getBedNumbers();
        } else {
            beds = generateBeds(dto.getWardType(), dto.getTotalBeds());
        }

        ward.setBedNumbersSet(Set.copyOf(beds));  // convert list → set
        ward.setOccupiedBedsSet(Set.of());        // initially empty
        ward.setTotalBeds(beds.size());

        WardEntity saved = wardRepository.save(ward);

        return mapToDTO(saved, "Ward created successfully");
    }

    // ✅ GET ALL WARDS
    public List<WardResponseDTO> getAllWards() {
        List<WardEntity> wards = wardRepository.findAll();
        List<WardResponseDTO> result = new ArrayList<>();
        for (WardEntity w : wards) {
            result.add(mapToDTO(w, "Fetched successfully"));
        }
        return result;
    }

    // ✅ GET WARD BY ID
    public WardResponseDTO getWardById(Long id) {
        WardEntity ward = wardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ward not found with ID: " + id));
        return mapToDTO(ward, "Fetched successfully");
    }

    // ✅ DELETE WARD
    public String deleteWard(Long id) {
        WardEntity ward = wardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ward not found with ID: " + id));
        wardRepository.delete(ward);
        return "Ward deleted successfully";
    }

    // ✅ GENERATE BED NUMBERS BASED ON WARD TYPE
    private List<String> generateBeds(WardType type, int totalBeds) {
        String prefix;
        switch (type) {
            case ICU -> prefix = "ICU-";
            case GENERAL -> prefix = "GEN-";
            case PRIVATE -> prefix = "PVT-";
            case SEMI_PRIVATE -> prefix = "SP-";
            case EMERGENCY -> prefix = "EMG-";
            default -> prefix = "BED-";
        }

        List<String> beds = new ArrayList<>();
        for (int i = 1; i <= totalBeds; i++) {
            beds.add(prefix + i);
        }
        return beds;
    }

    // ✅ MAPPER: WardEntity → WardResponseDTO
    private WardResponseDTO mapToDTO(WardEntity w, String message) {
        return new WardResponseDTO(
                w.getId(),
                w.getWardType(),
                w.getRoomNumber(),
                w.isOccupied(),
                w.getDescription(),
                w.getTotalBeds(),
                w.getAvailableBeds(),
                new ArrayList<>(w.getBedNumbersSet()),
                message
        );
    }
}
