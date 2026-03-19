package com.Hospital.Management.BE.dto;

import com.Hospital.Management.BE.entity.OtherCharge;
import com.Hospital.Management.BE.entity.WardType;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
public class BillResponseDTO {

    private Long billId;
    private Long patientId;
    private String patientName;
    private Long doctorId;
    private String doctorName;

    private LocalDate admissionDate;
    private LocalDate dischargeDate;
    private int stayDays;

    private List<WardStayDTO> wardStays;  // Ward-wise stays with bed numbers

    private Double wardCharges;
    private Double doctorFees;
    private Double labCharges;
    private Double medicineCharges;
    private List<OtherCharge> otherCharges;
    private Double totalAmount;
    private String status;
}
