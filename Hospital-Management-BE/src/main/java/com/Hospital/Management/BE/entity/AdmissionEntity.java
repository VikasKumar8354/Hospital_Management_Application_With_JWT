package com.Hospital.Management.BE.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Data
public class AdmissionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private UserEntity patient;

    private LocalDateTime admitDate;
    private LocalDateTime dischargeDate;
    private boolean active;

    @OneToMany(mappedBy = "admission", cascade = CascadeType.ALL)
    private Set<WardStayEntity> wardStays = new HashSet<>();
}
