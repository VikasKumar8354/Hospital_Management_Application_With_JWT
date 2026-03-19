package com.Hospital.Management.BE.dto;

import com.Hospital.Management.BE.entity.WardType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class WardDTO {

    @NotNull
    private WardType wardType;

    @NotBlank
    private String roomNumber;

    @NotNull
    private Integer totalBeds;

    private String description;

    private List<String> bedNumbers;
}
