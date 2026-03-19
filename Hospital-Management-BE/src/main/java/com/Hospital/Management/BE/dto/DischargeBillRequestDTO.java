package com.Hospital.Management.BE.dto;

import com.Hospital.Management.BE.entity.OtherCharge;
import lombok.Data;
import java.util.List;

@Data
public class DischargeBillRequestDTO {

    private Long patientId;       // Patient being billed
    private Long doctorId;        // Treating doctor
    private Long admissionId;     // Admission to discharge and bill

    private Double doctorFees;    // Doctor consultation fees
    private Double labCharges;    // Lab tests
    private Double medicineCharges; // Medicines
    private List<OtherCharge> otherCharges; // Any extra charges (like service charges)
}
