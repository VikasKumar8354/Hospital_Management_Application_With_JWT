package com.Hospital.Management.BE.dto;

import com.Hospital.Management.BE.entity.UserRole;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegisterUserDTO {

            // =========================
            // COMMON FIELDS (ALL ROLES)
            // =========================
            @NotBlank
            @Size(min = 2, max = 100)
            private String name;

            @NotBlank
            @Email
            @Size(max = 120)
            private String email;

            @NotBlank
            @Pattern(
                    regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
                    message = "Password must be strong"
            )
            private String password;

            @Enumerated
            @NotNull
            private UserRole userRole; // ADMIN, MINI_ADMIN, DOCTOR, PATIENT, STAFF

            @Min(0)
            @Max(120)
            private Integer age;

            @Pattern(regexp = "MALE|FEMALE|OTHER")
            private String gender;

            @Pattern(regexp = "^[6-9]\\d{9}$")
            private String phone;

            private String address;

            // =========================
            // DOCTOR FIELDS
            // =========================
            private String specialty;

            @DecimalMin(value = "0.0", inclusive = false)
            private Double fee;

            private String qualification;

            @Min(0)
            @Max(60)
            private Integer experienceYears;

            private String licenseNumber;

            private Set<DayOfWeek> availableDays;
            private LocalTime startTime;
            private LocalTime endTime;

            // =========================
            // PATIENT FIELDS
            // =========================
            @Pattern(regexp = "A\\+|A-|B\\+|B-|AB\\+|AB-|O\\+|O-", message = "Invalid blood group")
            private String bloodGroup;

            private String emergencyContactName;

            @Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid emergency contact phone")
            private String emergencyContactPhone;

            private String medicalHistory;
            private String allergies;
            private String insuranceProvider;
            private String insuranceNumber;

            // =========================
            // STAFF FIELDS
            // =========================
            private String staffType; // RECEPTIONIST, LAB, PHARMACY , NURSE

            @Min(0)
            @Max(40)
            private Integer nurseExperienceYears;

            private String nurseLicenseNumber;

            private String staffDepartment;

            @Pattern(regexp = "MORNING|EVENING|NIGHT", message = "Shift must be MORNING, EVENING or NIGHT")
            private String staffShift;

}