package com.Hospital.Management.BE.emailService;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final String fromEmail = "your_email@example.com";

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendEmail(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
    }

    // ✅ Add this method for OTP emails
    public void sendOtpEmail(String to, String otp) {
        String subject = "Your OTP Code";
        String body = "Your OTP is: " + otp + ". It is valid for 5 minutes.";
        sendEmail(to, subject, body);
    }
}