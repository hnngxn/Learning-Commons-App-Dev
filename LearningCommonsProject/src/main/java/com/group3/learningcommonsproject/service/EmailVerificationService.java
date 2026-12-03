package com.group3.learningcommonsproject.service;

import com.group3.learningcommonsproject.repository.EmailVerificationTokenRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.catalina.User;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailVerificationService {

    private final EmailVerificationTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    @Transactional
    public void generateVerificationToken(User user) {
        // Generate secure random token
        // Calculate expiration date
        // Save token
        // Send verification email
    }

    @Transactional
    public void verifyEmail(String token) {
        // Retrieve token
        // Check whether token exists
        // Check whether token has expired
        // Check whether token has already been used
        // Mark user as verified
        // Mark token as used
    }
}