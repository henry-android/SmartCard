package com.smartcard.backend.service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.smartcard.backend.entity.User;
import com.smartcard.backend.config.OnlineUserSessionListener;

@Service
public class PasswordResetService {
    private static final long OTP_TTL_SECONDS = 300;
    private static final long RESEND_COOLDOWN_SECONDS = 60;
    private static final int MAX_ATTEMPTS = 5;
    private static final int MAX_SENDS_PER_HOUR = 5;

    private final UserService userService;
    private final OtpMailService otpMailService;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom secureRandom = new SecureRandom();
    private final ConcurrentMap<String, ResetState> resetStates = new ConcurrentHashMap<>();

    public PasswordResetService(UserService userService, OtpMailService otpMailService,
            PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.otpMailService = otpMailService;
        this.passwordEncoder = passwordEncoder;
    }

    public void requestReset(String email) {
        long now = Instant.now().getEpochSecond();
        AtomicBoolean generated = new AtomicBoolean(false);
        resetStates.entrySet().removeIf(entry -> now - entry.getValue().windowStartedAt >= 7200);
        ResetState state = resetStates.compute(email, (key, current) -> {
            if (current == null || now - current.windowStartedAt >= 3600) {
                current = new ResetState(now);
            }
            if (current.sendCount >= MAX_SENDS_PER_HOUR
                    || now - current.lastSentAt < RESEND_COOLDOWN_SECONDS) {
                return current;
            }
            current.sendCount++;
            current.lastSentAt = now;
            current.expiresAt = now + OTP_TTL_SECONDS;
            current.attempts = 0;
            String otp = String.format("%06d", secureRandom.nextInt(1_000_000));
            current.otpHash = passwordEncoder.encode(otp);
            current.pendingOtp = otp;
            generated.set(true);
            return current;
        });

        if (generated.get()) {
            String codeToSend = state.pendingOtp;
            state.pendingOtp = null;
            userService.findByEmailIgnoreCase(email).filter(user -> Boolean.TRUE.equals(user.getEnabled()))
                    .ifPresent(user -> otpMailService.sendOtpEmail(email, codeToSend));
        }
    }

    public boolean resetPassword(String email, String otp, String newPassword) {
        if (email == null || otp == null || newPassword == null || newPassword.length() < 8) return false;
        long now = Instant.now().getEpochSecond();
        ResetState state = resetStates.get(email);
        if (state == null || state.otpHash == null || state.expiresAt <= now || state.attempts >= MAX_ATTEMPTS) {
            if (state != null) resetStates.remove(email, state);
            return false;
        }
        synchronized (state) {
            if (state.otpHash == null || state.expiresAt <= Instant.now().getEpochSecond()) return false;
            if (!passwordEncoder.matches(otp, state.otpHash)) {
                state.attempts++;
                if (state.attempts >= MAX_ATTEMPTS) resetStates.remove(email, state);
                return false;
            }
            User user = userService.findByEmailIgnoreCase(email)
                    .filter(value -> Boolean.TRUE.equals(value.getEnabled())).orElse(null);
            if (user == null) return false;
            user.setPassword(passwordEncoder.encode(newPassword));
            userService.saveUser(user);
            OnlineUserSessionListener.invalidateSessions(user.getId());
            resetStates.remove(email, state);
        }
        return true;
    }

    private static final class ResetState {
        private final long windowStartedAt;
        private long lastSentAt;
        private long expiresAt;
        private int sendCount;
        private int attempts;
        private String otpHash;
        private String pendingOtp;

        private ResetState(long now) {
            this.windowStartedAt = now;
            this.lastSentAt = now - RESEND_COOLDOWN_SECONDS;
        }
    }
}
