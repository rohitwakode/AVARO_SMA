package com.Lucifer.SocialMediaApp.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    @Autowired
    private JavaMailSender mailSender;

    public void sendOtpEmail(String email, String otp) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Avora | OTP Verification");

        message.setText(

                "Dear User,\n\n" +
                        "Welcome to AVORA!\n\n" +
                        "Your One-Time Password (OTP) for verification is: " + otp + "\n\n" +
                        "Please note that this OTP is valid for 5 minutes only. " +
                        "For your security, never share this OTP with anyone.\n\n" +
                        "If you did not request this verification, please ignore this email.\n\n" +
                        "Thank you for being part of AVORA!\n\n" +
                        "Best Regards,\n" +
                        "Team AVORA\n\n" +
                        "Your World. Your Moments. Your People.");

        mailSender.send(message);
    }
}
