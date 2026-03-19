package com.Hospital.Management.BE.security;

import com.Hospital.Management.BE.entity.UserEntity;
import com.Hospital.Management.BE.entity.UserRole;
import com.Hospital.Management.BE.entity.UserStatus;
import com.Hospital.Management.BE.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;


@Component
public class AdminDataLoader implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        String adminEmail = "raj20028354@gmail.com";

        // Check if admin already exists
        Optional<UserEntity> existingAdmin = userRepository.findByEmail(adminEmail);

        if (existingAdmin.isEmpty()) {

            UserEntity admin = new UserEntity();

            // =========================
            // COMMON FIELDS
            // =========================
            admin.setName("Hospital Admin");
            admin.setEmail(adminEmail);

            // ✅ Must satisfy your password regex
            admin.setPassword(passwordEncoder.encode("Saanvi@123"));

            admin.setUserRole(UserRole.ADMIN);
            admin.setStatus(UserStatus.APPROVED);
            admin.setEnabled(true);
            admin.setIsActive(true);

            // Optional: you can set default age, gender etc. if required by your DB rules
            admin.setAge(35);
            admin.setGender("MALE");

            // Save to DB
            userRepository.save(admin);

            System.out.println("✅ ADMIN CREATED SUCCESSFULLY");

        } else {
            System.out.println("ℹ️ ADMIN ALREADY EXISTS");
        }
    }
}