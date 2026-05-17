package com.quickbite.auth.service;

public interface OtpService {

    void sendRegisterOtp(String email);

    void verifyRegisterOtp(String email, String otp);

    void sendForgotPasswordOtp(String email);

    void resetPassword(String email, String otp, String newPassword);
}