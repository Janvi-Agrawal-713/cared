package cared.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String mailUser;

    public void sendOtp(String toEmail, String otp) {
        // If mail not configured, just log — don't crash
        if (mailSender == null || mailUser == null || mailUser.isBlank()) {
            System.out.println("=== EMAIL NOT CONFIGURED — OTP for " + toEmail + " is: " + otp + " ===");
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("CARED - Email Verification OTP");
            message.setText(
                "Dear User,\n\n" +
                "Your OTP for CARED email verification is: " + otp + "\n\n" +
                "This OTP is valid for 10 minutes.\n\n" +
                "Team CARED"
            );
            mailSender.send(message);
        } catch (Exception e) {
            // Log but don't crash — OTP is saved in DB, user can still verify
            System.out.println("=== EMAIL SEND FAILED — OTP for " + toEmail + " is: " + otp + " ===");
            System.out.println("Email error: " + e.getMessage());
        }
    }
}
