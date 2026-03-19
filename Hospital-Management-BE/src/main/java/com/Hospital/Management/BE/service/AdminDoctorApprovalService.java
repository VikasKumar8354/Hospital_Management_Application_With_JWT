package com.Hospital.Management.BE.service;

import com.Hospital.Management.BE.emailService.EmailService;
import com.Hospital.Management.BE.entity.UserEntity;
import com.Hospital.Management.BE.entity.UserRole;
import com.Hospital.Management.BE.entity.UserStatus;
import com.Hospital.Management.BE.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminDoctorApprovalService {

    @Autowired
    private UserRepository userRepository;
    private final EmailService emailService;

    /**
     * Get all doctors with PENDING status
     */
    public List<UserEntity> getPendingDoctors() {
        return userRepository.findByUserRoleAndStatus(UserRole.DOCTOR, UserStatus.PENDING);
    }



    /**
     * Approve a pending doctor by admin
     */
    public String approveDoctor(Long doctorId) {

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        UserEntity approver = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Approver not found"));

        if (approver.getUserRole() != UserRole.ADMIN) {
            throw new IllegalStateException("Only ADMIN can approve doctors");
        }

        UserEntity doctor = userRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalStateException("Doctor not found"));

        if (doctor.getUserRole() != UserRole.DOCTOR) {
            throw new IllegalStateException("User is not a doctor");
        }

        doctor.setStatus(UserStatus.APPROVED);
        userRepository.save(doctor);

        // ✅ Send email to doctor about approval
        String subject = "Your Doctor Account has been Approved";
        String body = "Hello " + doctor.getName() + ",\n\nYour doctor account has been approved by the Admin. You can now login and start using your account.";
        emailService.sendEmail(doctor.getEmail(), subject, body);

        return "Doctor approved successfully";
    }

    /**
     * Reject a pending doctor by ADMIN
     */
    public void rejectDoctor(Long doctorId) {

        UserEntity doctor = userRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found with id: " + doctorId));

        if (doctor.getUserRole() != UserRole.DOCTOR) {
            throw new IllegalArgumentException("User is not a doctor");
        }

        if (doctor.getStatus() == UserStatus.REJECTED) {
            throw new IllegalArgumentException("Doctor is already rejected");
        }

        // Update status
        doctor.setStatus(UserStatus.REJECTED);
        userRepository.save(doctor);

        // 📧 Email notification
        String subject = "Doctor Registration Rejected";
        String body =
                "Dear Dr. " + doctor.getName() + ",\n\n" +
                        "Your registration has been rejected by the hospital administration.\n\n" +
                        "Regards,\nHospital Management Team";

        emailService.sendEmail(doctor.getEmail(), subject, body);
    }

}
