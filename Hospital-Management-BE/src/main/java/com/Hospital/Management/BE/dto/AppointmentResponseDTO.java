package com.Hospital.Management.BE.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@AllArgsConstructor
public class AppointmentResponseDTO {

    private Long appointmentId;         // Appointment ID
    private LocalDate appointmentDate;  // Date of appointment
    private LocalTime startTime;        // Start time
    private LocalTime endTime;          // End time
    private Integer durationMinutes;    // Duration in minutes
    private String status;              // BOOKED / CANCELLED etc.
    private String message;             // Success message
}