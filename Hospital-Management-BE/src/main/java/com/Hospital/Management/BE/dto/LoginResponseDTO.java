package com.Hospital.Management.BE.dto;

import com.Hospital.Management.BE.entity.UserRole;
import lombok.Data;

@Data
public class LoginResponseDTO {

    private Long userId;
    private UserRole role;
    private String token;

    // Custom constructor
    public LoginResponseDTO(Long userId, UserRole role, String token) {
        this.userId = userId;
        this.role = role;
        this.token = "Bearer " + token;
    }
}
