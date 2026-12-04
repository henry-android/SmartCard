package com.smartcard.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.smartcard.backend.entity.User;

@ExtendWith(MockitoExtension.class)
class GoogleAuthServiceTest {
    @Mock
    private UserService userService;

    @Test
    void existingGoogleAccountUpdatesDisplayNameFromGoogleProfile() {
        User user = new User();
        user.setGoogleId("google-subject");
        user.setUsername("google_generated_username");

        when(userService.findByGoogleId("google-subject")).thenReturn(Optional.of(user));
        when(userService.saveUser(user)).thenReturn(user);

        GoogleAuthService googleAuthService = new GoogleAuthService(userService, "client-id");
        User result = googleAuthService.findOrCreateGoogleUser(
                "person@example.com",
                "google-subject",
                "Google Person",
                "https://example.com/avatar.png");

        assertSame(user, result);
        assertEquals("Google Person", result.getDisplayName());
        assertEquals("https://example.com/avatar.png", result.getAvatarUrl());
        verify(userService).saveUser(user);
    }
}
