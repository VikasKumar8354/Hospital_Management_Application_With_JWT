package com.Hospital.Management.BE.service;

import com.Hospital.Management.BE.dto.AppointmentDTO;
import com.Hospital.Management.BE.dto.AppointmentResponseDTO;
import com.Hospital.Management.BE.globalExceptionHandler.ResourceNotFoundException;
import com.Hospital.Management.BE.entity.AppointmentEntity;
import com.Hospital.Management.BE.entity.AppointmentStatus;
import com.Hospital.Management.BE.entity.UserEntity;
import com.Hospital.Management.BE.entity.UserRole;
import com.Hospital.Management.BE.repository.AppointmentRepository;
import com.Hospital.Management.BE.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;

    // =========================
    // ✅ Create Appointment
    // =========================
    public AppointmentEntity create(AppointmentDTO dto) {

        // 1️⃣ Fetch doctor and patient
        UserEntity doctor = userRepository.findById(dto.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));

        UserEntity patient = userRepository.findById(dto.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));

        // 2️⃣ Role checks
        if (doctor.getUserRole() != UserRole.DOCTOR) {
            throw new IllegalArgumentException("Selected user is not a doctor");
        }
        if (patient.getUserRole() != UserRole.PATIENT) {
            throw new IllegalArgumentException("Selected user is not a patient");
        }

        // 3️⃣ Appointment date cannot be in the past
        if (dto.getAppointmentDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Appointment date cannot be in the past");
        }

        // 4️⃣ Calculate start & end time
        LocalTime startTime = dto.getAppointmentTime();
        LocalTime endTime = startTime.plusMinutes(dto.getDurationMinutes());

        // 5️⃣ Doctor availability check
        LocalTime availableFrom = doctor.getStartTime();
        LocalTime availableTo = doctor.getEndTime();
        Set<DayOfWeek> availableDays = doctor.getAvailableDays();

        DayOfWeek appointmentDay = dto.getAppointmentDate().getDayOfWeek();

        if (!availableDays.contains(appointmentDay)) {
            throw new IllegalArgumentException(
                    "Doctor is not available on " + appointmentDay
            );
        }

        if (startTime.isBefore(availableFrom) || endTime.isAfter(availableTo)) {
            throw new IllegalArgumentException(
                    "Doctor is available only between " + availableFrom + " and " + availableTo
            );
        }

        // 6️⃣ Check overlapping appointments
        boolean conflict = appointmentRepository
                .existsByDoctorAndAppointmentDateAndStatusAndStartTimeLessThanAndEndTimeGreaterThan(
                        doctor,
                        dto.getAppointmentDate(),
                        AppointmentStatus.BOOKED,
                        endTime,
                        startTime
                );

        if (conflict) {
            throw new IllegalStateException("Doctor already has an appointment during this time");
        }

        // 7️⃣ Save appointment
        AppointmentEntity appointment = new AppointmentEntity();
        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
        appointment.setAppointmentDate(dto.getAppointmentDate());
        appointment.setStartTime(startTime);
        appointment.setEndTime(endTime);
        appointment.setDurationMinutes(dto.getDurationMinutes());
        appointment.setReason(dto.getReason());
        appointment.setStatus(AppointmentStatus.BOOKED);

        return appointmentRepository.save(appointment);
    }

    // =========================
    // ✅ Get all appointments for the logged-in doctor
    // =========================
    public List<AppointmentResponseDTO> getAppointmentsForLoggedInDoctor() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        UserEntity doctor = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));

        if (doctor.getUserRole() != UserRole.DOCTOR) {
            throw new IllegalArgumentException("User is not a doctor");
        }

        List<AppointmentEntity> appointments = appointmentRepository.findByDoctor(doctor);
        List<AppointmentResponseDTO> responseList = new ArrayList<>();

        for (AppointmentEntity a : appointments) {
            AppointmentResponseDTO dto = new AppointmentResponseDTO(
                    a.getId(),
                    a.getAppointmentDate(),
                    a.getStartTime(),
                    a.getEndTime(),
                    a.getDurationMinutes(),
                    a.getStatus().name(),
                    "Appointment fetched successfully"
            );
            responseList.add(dto);
        }

        return responseList;
    }

    // =========================
    // ✅ Get all appointments (ADMIN / MINI_ADMIN)
    // =========================
    public List<AppointmentResponseDTO> getAllAppointments() {
        List<AppointmentEntity> appointments = appointmentRepository.findAll();
        List<AppointmentResponseDTO> responseList = new ArrayList<>();

        for (AppointmentEntity a : appointments) {
            AppointmentResponseDTO dto = new AppointmentResponseDTO(
                    a.getId(),
                    a.getAppointmentDate(),
                    a.getStartTime(),
                    a.getEndTime(),
                    a.getDurationMinutes(),
                    a.getStatus().name(),
                    "Appointment fetched successfully"
            );
            responseList.add(dto);
        }

        return responseList;
    }

    // =========================
    // ✅ Get appointments by patient
    // =========================
    public List<AppointmentResponseDTO> getAppointmentsByPatient(Long patientId) {
        UserEntity patient = userRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));

        if (patient.getUserRole() != UserRole.PATIENT) {
            throw new IllegalArgumentException("User is not a patient");
        }

        List<AppointmentEntity> appointments = appointmentRepository.findByPatient(patient);
        List<AppointmentResponseDTO> responseList = new ArrayList<>();

        for (AppointmentEntity a : appointments) {
            AppointmentResponseDTO dto = new AppointmentResponseDTO(
                    a.getId(),
                    a.getAppointmentDate(),
                    a.getStartTime(),
                    a.getEndTime(),
                    a.getDurationMinutes(),
                    a.getStatus().name(),
                    "Patient appointments fetched successfully"
            );
            responseList.add(dto);
        }

        return responseList;
    }

    // =========================
    // ✅ Get appointments by date
    // =========================
    public List<AppointmentResponseDTO> getAppointmentsByDate(LocalDate date) {
        List<AppointmentEntity> appointments = appointmentRepository.findByAppointmentDate(date);
        List<AppointmentResponseDTO> responseList = new ArrayList<>();

        for (AppointmentEntity a : appointments) {
            AppointmentResponseDTO dto = new AppointmentResponseDTO(
                    a.getId(),
                    a.getAppointmentDate(),
                    a.getStartTime(),
                    a.getEndTime(),
                    a.getDurationMinutes(),
                    a.getStatus().name(),
                    "Appointments fetched for date " + date
            );
            responseList.add(dto);
        }

        return responseList;
    }

    // =========================
    // ✅ Get doctor schedule for a specific date
    // =========================
    public List<AppointmentResponseDTO> getDoctorScheduleForDate(Long doctorId, LocalDate date) {
        UserEntity doctor = userRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));

        if (doctor.getUserRole() != UserRole.DOCTOR) {
            throw new IllegalArgumentException("User is not a doctor");
        }

        List<AppointmentEntity> appointments =
                appointmentRepository.findByDoctorAndAppointmentDate(doctor, date);
        List<AppointmentResponseDTO> responseList = new ArrayList<>();

        for (AppointmentEntity a : appointments) {
            AppointmentResponseDTO dto = new AppointmentResponseDTO(
                    a.getId(),
                    a.getAppointmentDate(),
                    a.getStartTime(),
                    a.getEndTime(),
                    a.getDurationMinutes(),
                    a.getStatus().name(),
                    "Doctor schedule fetched successfully"
            );
            responseList.add(dto);
        }

        return responseList;
    }
}
