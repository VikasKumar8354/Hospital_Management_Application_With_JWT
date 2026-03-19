package com.Hospital.Management.BE.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class AdmissionResponseDTO {

    private Long id;
    private Long patientId;
    private LocalDateTime admitDate;
    private LocalDateTime dischargeDate;
    private Boolean active;
    private List<WardStayDTO> wardStays;
    private String message;
}
