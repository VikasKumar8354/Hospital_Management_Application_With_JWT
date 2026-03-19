package com.Hospital.Management.BE.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Set;

@Entity
@Table(
        name = "users",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "email"),
                @UniqueConstraint(columnNames = "phone")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // =========================
    // COMMON FIELDS
    // =========================
    @NotBlank
    @Size(min = 2, max = 100)
    @Column(nullable = false)
    private String name;

    @NotBlank
    @Email
    @Size(max = 120)
    @Column(nullable = false, unique = true)
    private String email;

    @NotNull
    @Column(nullable = false)
    private String password;

    @Min(0)
    @Max(120)
    private Integer age;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private UserStatus status;


    @Pattern(regexp = "MALE|FEMALE|OTHER", message = "Gender must be MALE, FEMALE, or OTHER")
    private String gender;

    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid Indian phone number")
    @Column(unique = true)
    private String phone;

    @Size(max = 255)
    private String address;

    @NotNull
    @Column(nullable = false)
    private Boolean isActive = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_role", nullable = false)
    private UserRole userRole; // enum with ADMIN, DOCTOR, MINI_ADMIN, PATIENT, STAFF

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    @Column(nullable = false)
    private Boolean enabled = true;

    // =========================
    // DOCTOR FIELDS
    // =========================
    @Size(max = 100)
    private String specialty;

    @DecimalMin(value = "0.0", inclusive = false)
    private Double fee;

    @Size(max = 150)
    private String qualification;

    @Min(0)
    @Max(60)
    private Integer experienceYears;

    @Size(max = 50)
    private String licenseNumber;

    @ElementCollection(targetClass = DayOfWeek.class)
    @CollectionTable(name = "doctor_available_days", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "day_of_week")
    @Enumerated(EnumType.STRING)
    private Set<DayOfWeek> availableDays;

    private LocalTime startTime;
    private LocalTime endTime;

    // =========================
    // PATIENT FIELDS
    // =========================
    @Pattern(regexp = "A\\+|A-|B\\+|B-|AB\\+|AB-|O\\+|O-", message = "Invalid blood group")
    private String bloodGroup;

    @Size(max = 100)
    private String emergencyContactName;

    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid emergency contact phone")
    private String emergencyContactPhone;

    @Column(columnDefinition = "TEXT")
    private String medicalHistory;

    @Size(max = 255)
    private String allergies;

    @Size(max = 100)
    private String insuranceProvider;

    @Size(max = 50)
    private String insuranceNumber;

    // =========================
    // STAFF FIELDS
    // =========================

    @Size(max = 100)
    private String staffType; // RECEPTIONIST, LAB, PHARMACY , NURSE

    @Min(0)
    @Max(40)
    private Integer nurseExperienceYears;

    @Size(max = 50)
    private String nurseLicenseNumber;

    @Size(max = 100)
    private String staffDepartment;

    @Pattern(regexp = "MORNING|EVENING|NIGHT", message = "Shift must be MORNING, EVENING or NIGHT")
    private String staffShift;
}

