package com.Hospital.Management.BE.dto;

import com.Hospital.Management.BE.entity.WardType;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class WardResponseDTO {

    private Long id;
    private WardType wardType;
    private String roomNumber;
    private Boolean occupied;
    private String description;
    private Integer totalBeds;
    private Integer availableBeds;
    private List<String> bedNumbers;
    private String message;
}
