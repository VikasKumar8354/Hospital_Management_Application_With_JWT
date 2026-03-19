package com.Hospital.Management.BE.dto;

import com.Hospital.Management.BE.entity.WardType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WardStayDTO {

    private WardType wardType;
    private String roomNumber;
    private String bedNumber;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
}
