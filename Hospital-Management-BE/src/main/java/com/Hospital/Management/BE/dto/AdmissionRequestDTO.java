package com.Hospital.Management.BE.dto;

import com.Hospital.Management.BE.entity.WardType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AdmissionRequestDTO {

    @NotNull
    private Long patientId;

    @NotNull
    private WardType wardType;

    @NotNull
    private String roomNumber;
}
