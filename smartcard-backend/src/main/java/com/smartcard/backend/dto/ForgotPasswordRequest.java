package com.smartcard.backend.dto;

public record ForgotPasswordRequest(String email, String otp, String newPassword) {}
