package com.Hospital.Management.BE.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionResponseDTO {

    private Long id;
    private Long patientId;
    private String fileName;
    private LocalDateTime uploadTime;
    private String message;
}