package com.group3.learningcommonsproject.service;

import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String from;

    public void sendVerificationEmail(String recipient, String verificationUrl) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(from);
        message.setTo(recipient);
        message.setSubject("Confirm your email address");

        message.setText("""
                Hello,

                Thank you for registering!

                Please click the following link to verify your email:

                %s

                If you did not create this account, ignore this email.
                """.formatted(verificationUrl));

        mailSender.send(message);
    }
}