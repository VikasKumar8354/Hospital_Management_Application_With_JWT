package com.Hospital.Management.BE.dto;

import lombok.*;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionRequestDTO {
    private Long patientId;
    private MultipartFile file;
}