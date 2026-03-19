package com.Hospital.Management.BE.service;

import com.Hospital.Management.BE.dto.*;
import com.Hospital.Management.BE.entity.*;
import com.Hospital.Management.BE.repository.AdmissionRepository;
import com.Hospital.Management.BE.repository.BillRepository;
import com.Hospital.Management.BE.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
@Service
@RequiredArgsConstructor
public class BillService {

    private final AdmissionRepository admissionRepository;
    private final UserRepository userRepository;
    private final BillRepository billRepository; // for saving bills

    public BillResponseDTO generateBill(DischargeBillRequestDTO dto) {

        // 1️⃣ Fetch admission
        AdmissionEntity admission = admissionRepository.findById(dto.getAdmissionId())
                .orElseThrow(() -> new RuntimeException("Admission not found"));

        if (!admission.isActive()) {
            throw new RuntimeException("Patient already discharged");
        }

        // 2️⃣ Close ongoing ward stays
        for (WardStayEntity stay : admission.getWardStays()) {
            if (stay.getEndDate() == null) stay.setEndDate(LocalDateTime.now());
        }

        // 3️⃣ Calculate ward charges
        int totalDays = 0;
        double wardCharges = 0.0;
        List<WardStayDTO> wardStayDTOs = new ArrayList<>();

        for (WardStayEntity stay : admission.getWardStays()) {
            long days = ChronoUnit.DAYS.between(stay.getStartDate(), stay.getEndDate()) + 1;
            totalDays += days;
            wardCharges += days * stay.getWardType().getChargePerDay();

            WardStayDTO stayDTO = new WardStayDTO();
            stayDTO.setWardType(stay.getWardType());
            stayDTO.setRoomNumber(stay.getRoomNumber());
            stayDTO.setBedNumber(stay.getBedNumber());
            stayDTO.setStartDate(stay.getStartDate());
            stayDTO.setEndDate(stay.getEndDate());
            wardStayDTOs.add(stayDTO);
        }

        // 4️⃣ Fetch doctor info
        UserEntity doctor = userRepository.findById(dto.getDoctorId())
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        // 5️⃣ Calculate total amount
        double totalAmount = wardCharges
                + safeDouble(dto.getDoctorFees())
                + safeDouble(dto.getLabCharges())
                + safeDouble(dto.getMedicineCharges());

        if (dto.getOtherCharges() != null) {
            for (OtherCharge oc : dto.getOtherCharges()) {
                totalAmount += safeDouble(oc.getAmount());
            }
        }

        // 6️⃣ Create and save BillEntity
        BillEntity bill = new BillEntity();
        bill.setPatient(admission.getPatient());
        bill.setDoctor(doctor);
        bill.setAdmissionDate(admission.getAdmitDate().toLocalDate());
        bill.setDischargeDate(LocalDateTime.now().toLocalDate());
        bill.setStayDays(totalDays);
        bill.setWardCharges(wardCharges);
        bill.setDoctorFees(safeDouble(dto.getDoctorFees()));
        bill.setLabCharges(safeDouble(dto.getLabCharges()));
        bill.setMedicineCharges(safeDouble(dto.getMedicineCharges()));
        bill.setOtherCharges(dto.getOtherCharges());
        bill.setTotalAmount(totalAmount);
        bill.setStatus(BillStatus.PAID);

        billRepository.save(bill);

        // 7️⃣ Mark admission as discharged
        admission.setActive(false);
        admissionRepository.save(admission);

        // 8️⃣ Return response DTO
        return new BillResponseDTO(
                bill.getId(),
                admission.getPatient().getId(),
                admission.getPatient().getName(),
                doctor.getId(),
                doctor.getName(),
                admission.getAdmitDate().toLocalDate(),
                LocalDateTime.now().toLocalDate(),
                totalDays,
                wardStayDTOs,
                wardCharges,
                safeDouble(dto.getDoctorFees()),
                safeDouble(dto.getLabCharges()),
                safeDouble(dto.getMedicineCharges()),
                dto.getOtherCharges(),
                totalAmount,
                "PAID"
        );
    }

    private double safeDouble(Double value) {
        return value != null ? value : 0.0;
    }
}
