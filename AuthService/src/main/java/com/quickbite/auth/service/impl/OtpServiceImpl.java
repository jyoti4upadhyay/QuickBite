package com.quickbite.auth.service.impl;

import com.quickbite.auth.exception.AuthException;
import com.quickbite.auth.repository.RefreshTokenRepository;
import com.quickbite.auth.repository.UserRepository;
import com.quickbite.auth.service.OtpService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class OtpServiceImpl implements OtpService {

    private final JavaMailSender mailSender;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenRepository refreshTokenRepository;

    private final Map<String, OtpData> otpStore = new ConcurrentHashMap<>();

    @Override
    public void sendRegisterOtp(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new AuthException("Email already registered", HttpStatus.CONFLICT);
        }

        sendOtp(email, "QuickBite Email Verification OTP");
    }

    @Override
    public void verifyRegisterOtp(String email, String otp) {
        verifyOtp(email, otp);
    }

    @Override
    public void sendForgotPasswordOtp(String email) {
        if (!userRepository.existsByEmail(email)) {
            throw new AuthException("Email not found", HttpStatus.NOT_FOUND);
        }

        sendOtp(email, "QuickBite Forgot Password OTP");
    }

    @Override
    public void resetPassword(String email, String otp, String newPassword) {
        verifyOtp(email, otp);

        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AuthException("User not found", HttpStatus.NOT_FOUND));

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        refreshTokenRepository.revokeAllByUser(user);
    }

    private void sendOtp(String email, String subject) {
        String otp = String.valueOf(new Random().nextInt(900000) + 100000);

        otpStore.put(email, new OtpData(otp, LocalDateTime.now().plusMinutes(5)));

        try {
            SimpleMailMessage message = new SimpleMailMessage();

            message.setFrom("quickbite.official.app@gmail.com");
            message.setTo(email);
            message.setSubject(subject);
            message.setText(
                    "Hello,\n\n" +
                            "Your QuickBite OTP is: " + otp + "\n\n" +
                            "This OTP is valid for 5 minutes.\n\n" +
                            "Do not share this OTP with anyone.\n\n" +
                            "Regards,\nQuickBite Team"
            );

            mailSender.send(message);
            log.info("OTP email sent successfully to {}", email);

        } catch (Exception e) {
            otpStore.remove(email);
            log.error("Failed to send OTP email to {}", email, e);

            throw new AuthException(
                    "Unable to send OTP email. Please check SMTP configuration.",
                    HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    private void verifyOtp(String email, String otp) {
        OtpData data = otpStore.get(email);

        if (data == null) {
            throw new AuthException("OTP not requested or expired", HttpStatus.BAD_REQUEST);
        }

        if (LocalDateTime.now().isAfter(data.expiresAt())) {
            otpStore.remove(email);
            throw new AuthException("OTP expired", HttpStatus.BAD_REQUEST);
        }

        if (!data.otp().equals(otp)) {
            throw new AuthException("Invalid OTP", HttpStatus.BAD_REQUEST);
        }

        otpStore.remove(email);
    }

    private record OtpData(String otp, LocalDateTime expiresAt) {
    }
}