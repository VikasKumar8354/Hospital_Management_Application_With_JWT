package com.Hospital.Management.BE.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bills")
@Data
public class BillEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private UserEntity patient;

    @ManyToOne
    private UserEntity doctor;

    private LocalDate admissionDate;
    private LocalDate dischargeDate;

    private Integer stayDays;

    private Double wardCharges;
    private Double doctorFees;
    private Double labCharges;
    private Double medicineCharges;

    @ElementCollection
    @CollectionTable(name = "bill_other_charges", joinColumns = @JoinColumn(name = "bill_id"))
    private List<OtherCharge> otherCharges = new ArrayList<>();

    private Double totalAmount;

    @Enumerated(EnumType.STRING)
    private BillStatus status;
}
