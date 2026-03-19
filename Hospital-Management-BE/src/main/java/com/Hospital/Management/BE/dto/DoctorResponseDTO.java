package com.Hospital.Management.BE.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalTime;
import java.util.Set;

@Data
@AllArgsConstructor
public class DoctorResponseDTO {

    private Long id;
    private String name;
    private String specialty;
    private Double fee;
    private String qualification;
    private Integer experienceYears;
    private Set<String> availableDays;
    private LocalTime startTime;
    private LocalTime endTime;
}
