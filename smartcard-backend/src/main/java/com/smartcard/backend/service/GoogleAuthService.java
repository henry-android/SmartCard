package com.smartcard.backend.service;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Collections;
import java.util.Date;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.smartcard.backend.entity.User;

@Service
public class GoogleAuthService {
    private final UserService userService;
    private final String clientId;

    public GoogleAuthService(UserService userService,
            @Value("${GOOGLE_CLIENT_ID:}") String clientId) {
        this.userService = userService;
        this.clientId = clientId;
    }

    public User authenticate(String credential) {
        if (clientId == null || clientId.isBlank()) {
            throw new IllegalStateException("Google login is not configured on the server.");
        }
        if (credential == null || credential.isBlank()) {
            throw new IllegalArgumentException("Google credential is missing.");
        }

        try {
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
                    new NetHttpTransport(), GsonFactory.getDefaultInstance())
                    .setAudience(Collections.singletonList(clientId))
                    .build();
            GoogleIdToken idToken = verifier.verify(credential);
            if (idToken == null) {
                throw new IllegalArgumentException("Google credential is invalid or expired.");
            }

            GoogleIdToken.Payload payload = idToken.getPayload();
            String email = payload.getEmail();
            if (email == null || email.isBlank() || !Boolean.TRUE.equals(payload.getEmailVerified())) {
                throw new IllegalArgumentException("A verified Google email is required.");
            }

            String googleId = payload.getSubject();
            if (googleId == null || googleId.isBlank()) {
                throw new IllegalArgumentException("Google account identifier is missing.");
            }
            User user = userService.findByGoogleId(googleId).orElseGet(() -> {
                User existingUser = userService.findByEmail(email).orElse(null);
                if (existingUser != null) {
                    existingUser.setGoogleId(googleId);
                    if (existingUser.getAvatarUrl() == null || existingUser.getAvatarUrl().isBlank()) {
                        existingUser.setAvatarUrl((String) payload.get("picture"));
                    }
                    return userService.saveUser(existingUser);
                }
                return createGoogleUser(payload, email, googleId);
            });
            if (Boolean.FALSE.equals(user.getEnabled())) {
                throw new IllegalArgumentException("This account is disabled.");
            }
            return user;
        } catch (GeneralSecurityException | IOException exception) {
            throw new IllegalStateException("Could not verify the Google credential.", exception);
        }
    }

    private User createGoogleUser(GoogleIdToken.Payload payload, String email, String googleId) {
        User user = new User();
        user.setEmail(email);
        user.setGoogleId(googleId);
        user.setUsername("google_" + UUID.randomUUID().toString().replace("-", ""));
        user.setPassword(null);
        user.setAvatarUrl((String) payload.get("picture"));
        user.setEnabled(true);
        user.setFailedLoginAttempts(0);
        user.setCreatedAt(new Date());
        return userService.saveUserWithRole(user, "USER");
    }
}
