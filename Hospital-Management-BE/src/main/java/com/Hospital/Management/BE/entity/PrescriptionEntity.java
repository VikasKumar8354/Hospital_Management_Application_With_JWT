package com.Hospital.Management.BE.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "prescriptions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long patientId;
    private Long doctorId;

    private LocalDateTime prescribedDateTime;

    @Lob
    @Column(name = "prescription_image", columnDefinition = "LONGBLOB")
    private byte[] prescriptionImage;
}
