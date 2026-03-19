package com.Hospital.Management.BE.emailService;

import lombok.AllArgsConstructor;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class OtpDetails {

    private String otp;
    private LocalDateTime expiry;
}