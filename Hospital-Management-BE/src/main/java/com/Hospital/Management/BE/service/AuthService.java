package com.Hospital.Management.BE.service;

import com.Hospital.Management.BE.createCustomExceptions.EmailAlreadyExistsException;
import com.Hospital.Management.BE.dto.LoginResponseDTO;
import com.Hospital.Management.BE.dto.RegisterUserDTO;
import com.Hospital.Management.BE.emailService.EmailService;
import com.Hospital.Management.BE.emailService.OtpDetails;
import com.Hospital.Management.BE.entity.UserEntity;
import com.Hospital.Management.BE.entity.UserRole;
import com.Hospital.Management.BE.entity.UserStatus;
import com.Hospital.Management.BE.repository.UserRepository;
import com.Hospital.Management.BE.security.JwtUtil;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
@AllArgsConstructor
public class AuthService {

    @Autowired
    private final UserRepository userRepository;

    @Autowired
    private final PasswordEncoder passwordEncoder;

    @Autowired
    private final JwtUtil jwtUtil;

    @Autowired
    private final EmailService emailService;

    // In-memory OTP store (thread-safe)
    private final Map<String, OtpDetails> otpStore = new ConcurrentHashMap<>();

    /**
     * Register a user by MINI_ADMIN.
     * Doctors require Admin approval, other roles are auto-approved.
     */
    public UserEntity registerUser(RegisterUserDTO dto, UserRole createdByRole) {
        // 1. Self-registration is not allowed
        if (createdByRole == null) {
            throw new IllegalArgumentException("Self-registration is not allowed. MINI_ADMIN must create the user.");
        }

        // 2. Check if email already exists
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new EmailAlreadyExistsException("Email already registered: " + dto.getEmail());
        }

        // 3. Create user entity
        UserEntity user = new UserEntity();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setUserRole(dto.getUserRole());
        user.setAge(dto.getAge());
        user.setGender(dto.getGender());
        user.setPhone(dto.getPhone());
        user.setAddress(dto.getAddress());

        // Role-specific fields
        if (dto.getUserRole() == UserRole.DOCTOR) {
            user.setSpecialty(dto.getSpecialty());
            user.setFee(dto.getFee());
            user.setQualification(dto.getQualification());
            user.setExperienceYears(dto.getExperienceYears());
            user.setLicenseNumber(dto.getLicenseNumber());
            user.setAvailableDays(dto.getAvailableDays());
            user.setStartTime(dto.getStartTime());
            user.setEndTime(dto.getEndTime());

            user.setStatus(UserStatus.PENDING);

            // ✅ Notify all ADMIN users
            List<UserEntity> admins = userRepository.findByUserRole(UserRole.ADMIN);
            String subject = "New Doctor Registration Pending Approval";
            String body = "Doctor " + user.getName() + " (" + user.getEmail() + ") has registered and is pending your approval.";
            admins.forEach(admin -> emailService.sendEmail(admin.getEmail(), subject, body));

        } else if (dto.getUserRole() == UserRole.PATIENT) {
            user.setBloodGroup(dto.getBloodGroup());
            user.setEmergencyContactName(dto.getEmergencyContactName());
            user.setEmergencyContactPhone(dto.getEmergencyContactPhone());
            user.setMedicalHistory(dto.getMedicalHistory());
            user.setAllergies(dto.getAllergies());
            user.setInsuranceProvider(dto.getInsuranceProvider());
            user.setInsuranceNumber(dto.getInsuranceNumber());

            user.setStatus(UserStatus.APPROVED); // Auto-approved
        } else if (dto.getUserRole() == UserRole.STAFF) {
            user.setStaffType(dto.getStaffType());
            user.setStaffDepartment(dto.getStaffDepartment());
            user.setNurseExperienceYears(dto.getNurseExperienceYears());
            user.setNurseLicenseNumber(dto.getNurseLicenseNumber());
            user.setStaffShift(dto.getStaffShift());

            user.setStatus(UserStatus.APPROVED); // Auto-approved
        } else if (dto.getUserRole() == UserRole.MINI_ADMIN || dto.getUserRole() == UserRole.ADMIN) {
            // Only existing ADMIN can create ADMIN or MINI_ADMIN
            if (createdByRole != UserRole.ADMIN) {
                throw new IllegalArgumentException("Only ADMIN can create ADMIN or MINI_ADMIN users.");
            }
            user.setStatus(UserStatus.APPROVED);
        }

        // 4. Save user
        return userRepository.save(user);
    }

    /**
     * Login user
     */
    public LoginResponseDTO login(String email, String rawPassword) {

        // 1️⃣ Find user
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        // 2️⃣ Check password
        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        // 3️⃣ Check approval
        if (user.getStatus() != UserStatus.APPROVED) {
            throw new IllegalStateException("User is not approved yet. Cannot login.");
        }

        // 4️⃣ Generate JWT using your JwtUtil
        String token = jwtUtil.generateToken(user.getEmail(), user.getUserRole().name());

        // 5️⃣ Return clean response
        return new LoginResponseDTO(
                user.getId(),
                user.getUserRole(),
                token
        );
    }

    // ===============================
    // SEND OTP FOR FORGOT PASSWORD
    // ===============================
    public void forgotPassword(String email) {

        // Check if user exists
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Email not registered"));

        // Generate 6-digit OTP
        String otp = String.valueOf(100000 + new Random().nextInt(900000));
        LocalDateTime expiry = LocalDateTime.now().plusMinutes(5);

        // Store in memory only
        otpStore.put(email, new OtpDetails(otp, expiry));

        // Send email
        emailService.sendOtpEmail(email, otp);
    }

    // ===============================
    // RESET PASSWORD WITH OTP
    // ===============================
    public void resetPassword(String email, String otp, String newPassword) {

        // 1️⃣ Check if OTP exists
        OtpDetails otpDetails = otpStore.get(email);
        if (otpDetails == null) {
            throw new IllegalStateException("OTP not found or expired");
        }

        // 2️⃣ Check expiry
        if (LocalDateTime.now().isAfter(otpDetails.getExpiry())) {
            otpStore.remove(email);
            throw new IllegalStateException("OTP expired");
        }

        // 3️⃣ Check OTP
        if (!otpDetails.getOtp().equals(otp)) {
            throw new IllegalArgumentException("Invalid OTP");
        }

        // 4️⃣ Update password
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        // 5️⃣ Remove OTP
        otpStore.remove(email);
    }
}