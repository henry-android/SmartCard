package com.smartcard.backend.service;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Collections;
import java.util.Date;
import java.util.Objects;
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
            String displayName = (String) payload.get("name");
            String picture = (String) payload.get("picture");
            if (email == null || email.isBlank() || !Boolean.TRUE.equals(payload.getEmailVerified())) {
                throw new IllegalArgumentException("A verified Google email is required.");
            }

            String googleId = payload.getSubject();
            if (googleId == null || googleId.isBlank()) {
                throw new IllegalArgumentException("Google account identifier is missing.");
            }
            User user = findOrCreateGoogleUser(email, googleId, displayName, picture);
            if (Boolean.FALSE.equals(user.getEnabled())) {
                throw new IllegalArgumentException("This account is disabled.");
            }
            return user;
        } catch (GeneralSecurityException | IOException exception) {
            throw new IllegalStateException("Could not verify the Google credential.", exception);
        }
    }

    User findOrCreateGoogleUser(String email, String googleId, String displayName, String picture) {
        User user = userService.findByGoogleId(googleId).orElse(null);
        if (user == null) {
            user = userService.findByEmail(email).orElse(null);
        }
        if (user != null) {
            return updateGoogleProfile(user, googleId, displayName, picture);
        }
        return createGoogleUser(email, googleId, displayName, picture);
    }

    private User updateGoogleProfile(User user, String googleId, String displayName, String picture) {
        boolean changed = false;
        if (!Objects.equals(user.getGoogleId(), googleId)) {
            user.setGoogleId(googleId);
            changed = true;
        }
        if (displayName != null && !displayName.isBlank()
                && !Objects.equals(user.getDisplayName(), displayName)) {
            user.setDisplayName(displayName);
            changed = true;
        }
        if (picture != null && !picture.isBlank()
                && !Objects.equals(user.getAvatarUrl(), picture)) {
            user.setAvatarUrl(picture);
            changed = true;
        }
        return changed ? userService.saveUser(user) : user;
    }

    private User createGoogleUser(String email, String googleId, String displayName, String picture) {
        User user = new User();
        user.setEmail(email);
        user.setGoogleId(googleId);
        user.setUsername("google_" + UUID.randomUUID().toString().replace("-", ""));
        user.setDisplayName(displayName);
        user.setPassword(null);
        user.setAvatarUrl(picture);
        user.setEnabled(true);
        user.setFailedLoginAttempts(0);
        user.setCreatedAt(new Date());
        return userService.saveUserWithRole(user, "USER");
    }
}
