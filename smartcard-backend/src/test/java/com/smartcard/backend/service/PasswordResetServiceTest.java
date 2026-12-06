package com.smartcard.backend.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.smartcard.backend.entity.User;

@ExtendWith(MockitoExtension.class)
class PasswordResetServiceTest {
    @Mock private UserService userService;
    @Mock private OtpMailService otpMailService;

    private BCryptPasswordEncoder encoder;
    private PasswordResetService passwordResetService;

    @BeforeEach
    void setUp() {
        encoder = new BCryptPasswordEncoder();
        passwordResetService = new PasswordResetService(userService, otpMailService, encoder);
    }

    @Test
    void sendsCodeAndStoresNewPasswordAsBcrypt() {
        User user = new User();
        user.setEmail("learner@example.com");
        user.setEnabled(true);
        when(userService.findByEmailIgnoreCase("learner@example.com")).thenReturn(java.util.Optional.of(user));

        passwordResetService.requestReset("learner@example.com");

        org.mockito.ArgumentCaptor<String> codeCaptor = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(otpMailService).sendOtpEmail(eq("learner@example.com"), codeCaptor.capture());
        String code = codeCaptor.getValue();
        assertTrue(code.matches("\\d{6}"));
        assertTrue(passwordResetService.resetPassword("learner@example.com", code, "new-password-123"));
        assertTrue(encoder.matches("new-password-123", user.getPassword()));
        verify(userService).saveUser(user);
        assertFalse(passwordResetService.resetPassword("learner@example.com", code, "another-password"));
    }

    @Test
    void invalidCodeDoesNotChangePasswordAndIsLimited() {
        User user = new User();
        user.setEnabled(true);
        when(userService.findByEmailIgnoreCase("learner@example.com")).thenReturn(java.util.Optional.of(user));
        passwordResetService.requestReset("learner@example.com");
        org.mockito.ArgumentCaptor<String> codeCaptor = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(otpMailService).sendOtpEmail(eq("learner@example.com"), codeCaptor.capture());
        String wrongCode = codeCaptor.getValue().equals("000000") ? "000001" : "000000";

        for (int i = 0; i < 5; i++) {
            assertFalse(passwordResetService.resetPassword("learner@example.com", wrongCode, "new-password-123"));
        }
        assertFalse(passwordResetService.resetPassword("learner@example.com", wrongCode, "new-password-123"));
        verify(userService, never()).saveUser(user);
    }
}
