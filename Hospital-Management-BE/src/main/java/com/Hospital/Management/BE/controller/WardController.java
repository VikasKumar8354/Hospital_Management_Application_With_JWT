package com.Hospital.Management.BE.controller;

import com.Hospital.Management.BE.dto.WardDTO;
import com.Hospital.Management.BE.dto.WardResponseDTO;
import com.Hospital.Management.BE.service.WardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wards")
@RequiredArgsConstructor
public class WardController {

    private final WardService wardService;

    // ================= CREATE WARD =================
    @PreAuthorize("hasAnyRole('ADMIN','MINI_ADMIN')")
    @PostMapping("/create")
    public ResponseEntity<WardResponseDTO> createWard(
            @Valid @RequestBody WardDTO dto
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(wardService.createWard(dto));
    }

    // ================= GET ALL =================
    @PreAuthorize("hasAnyRole('ADMIN','MINI_ADMIN','DOCTOR')")
    @GetMapping
    public ResponseEntity<List<WardResponseDTO>> getAllWards() {
        return ResponseEntity.ok(wardService.getAllWards());
    }

    // ================= GET BY ID =================
    @PreAuthorize("hasAnyRole('ADMIN','MINI_ADMIN','DOCTOR')")
    @GetMapping("/{id}")
    public ResponseEntity<WardResponseDTO> getWardById(@PathVariable Long id) {
        return ResponseEntity.ok(wardService.getWardById(id));
    }

    // ================= DELETE =================
    @PreAuthorize("hasAnyRole('ADMIN','MINI_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteWard(@PathVariable Long id) {
        return ResponseEntity.ok(wardService.deleteWard(id));
    }
}
