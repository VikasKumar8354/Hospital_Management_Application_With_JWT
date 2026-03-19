package com.Hospital.Management.BE.controller;

import com.Hospital.Management.BE.dto.AppointmentDTO;
import com.Hospital.Management.BE.dto.AppointmentResponseDTO;
import com.Hospital.Management.BE.entity.AppointmentEntity;
import com.Hospital.Management.BE.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;


@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    // =========================
    // CREATE APPOINTMENT
    // =========================
    @PreAuthorize("hasRole('PATIENT')")
    @PostMapping("/appointment")
    public ResponseEntity<AppointmentResponseDTO> createAppointment(
            @RequestBody @Valid AppointmentDTO dto
    ) {
        AppointmentEntity appointment = appointmentService.create(dto);

        AppointmentResponseDTO response = new AppointmentResponseDTO(
                appointment.getId(),
                appointment.getAppointmentDate(),
                appointment.getStartTime(),
                appointment.getEndTime(),
                appointment.getDurationMinutes(),
                appointment.getStatus().name(),
                "Appointment booked successfully"
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    // ✅ Get all appointments for logged-in doctor
    @PreAuthorize("hasAnyRole('MINI_ADMIN','DOCTOR')")
    @GetMapping("/getAll/appointments")
    public ResponseEntity<List<AppointmentResponseDTO>> getMyAppointments() {
        List<AppointmentResponseDTO> appointments = appointmentService.getAppointmentsForLoggedInDoctor();
        return ResponseEntity.ok(appointments);
    }

    // ✅ Get all appointments for ADMIN / MINI_ADMIN
    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN','MINI_ADMIN','DOCTOR')")
    public ResponseEntity<List<AppointmentResponseDTO>> getAllAppointments() {
        List<AppointmentResponseDTO> appointments = appointmentService.getAllAppointments();
        return ResponseEntity.ok(appointments);
    }

    // ✅ 1. Get all appointments of a patient
    @PreAuthorize("hasAnyRole('MINI_ADMIN','DOCTOR')")
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<AppointmentResponseDTO>> getAppointmentsByPatient(
            @PathVariable Long patientId
    ) {
        return ResponseEntity.ok(
                appointmentService.getAppointmentsByPatient(patientId)
        );
    }

    // ✅ 2. Get appointments by date
    @GetMapping("/by-date")
    @PreAuthorize("hasAnyRole('ADMIN','MINI_ADMIN','DOCTOR')")
    public ResponseEntity<List<AppointmentResponseDTO>> getAppointmentsByDate(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date
    ) {
        return ResponseEntity.ok(
                appointmentService.getAppointmentsByDate(date)
        );
    }

    // ✅ 3. Get doctor schedule for a specific date
    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<AppointmentResponseDTO>> getDoctorScheduleForDate(
            @PathVariable Long doctorId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date
    ) {
        return ResponseEntity.ok(
                appointmentService.getDoctorScheduleForDate(doctorId, date)
        );
    }
}