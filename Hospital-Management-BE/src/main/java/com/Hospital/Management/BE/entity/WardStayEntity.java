package com.Hospital.Management.BE.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class WardStayEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private AdmissionEntity admission;

    @ManyToOne
    private UserEntity patient;

    @ManyToOne
    private WardEntity ward;

    @Enumerated(EnumType.STRING)
    private WardType wardType;

    private String roomNumber;
    private String bedNumber;

    private LocalDateTime startDate;
    private LocalDateTime endDate;
}
