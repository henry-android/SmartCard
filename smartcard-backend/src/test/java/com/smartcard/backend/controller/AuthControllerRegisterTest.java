package com.smartcard.backend.controller;

import com.smartcard.backend.entity.User;
import com.smartcard.backend.service.UserService;
import com.smartcard.backend.service.GoogleAuthService;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import com.smartcard.backend.entity.Role;

@ExtendWith(MockitoExtension.class)
class AuthControllerRegisterTest {
    @Mock
    private UserService userService;

    @Mock
    private GoogleAuthService googleAuthService;

    @Mock
    private HttpSession session;

    private AuthApiController authController;

    @BeforeEach
    void setUp() {
        authController = new AuthApiController(userService, googleAuthService, new BCryptPasswordEncoder());
    }

    @Test
    void dangKy_ThanhCong() {
        AuthApiController.SignupRequest request =
                new AuthApiController.SignupRequest("testuser", "test@example.com", "password", "password");

        when(userService.findByUsername("testuser")).thenReturn(Optional.empty());
        when(userService.findByEmail("test@example.com")).thenReturn(Optional.empty());
        when(userService.saveUser(any(User.class))).thenAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);
            savedUser.setId(1);
            Role role = new Role();
            role.setName("USER");
            savedUser.setRole(role);
            savedUser.setAvatarUrl("");
            return savedUser;
        });

        ResponseEntity<?> response = authController.signup(request, session);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        verify(userService).saveUser(org.mockito.ArgumentMatchers.argThat(
                savedUser -> savedUser.getPassword() != null
                        && savedUser.getPassword().startsWith("$2")
                        && new BCryptPasswordEncoder().matches("password", savedUser.getPassword())));
    }

    @Test
    void dangKy_TenDangNhapDaTonTai() {
        AuthApiController.SignupRequest request =
                new AuthApiController.SignupRequest("testuser", "test@example.com", "password", "password");

        when(userService.findByUsername("testuser")).thenReturn(Optional.of(new User()));

        ResponseEntity<?> response = authController.signup(request, session);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void dangKy_EmailDaTonTai() {
        AuthApiController.SignupRequest request =
                new AuthApiController.SignupRequest("testuser", "test@example.com", "password", "password");

        when(userService.findByUsername("testuser")).thenReturn(Optional.empty());
        when(userService.findByEmail("test@example.com")).thenReturn(Optional.of(new User()));

        ResponseEntity<?> response = authController.signup(request, session);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void dangKy_MatKhauXacNhanKhongKhop() {
        AuthApiController.SignupRequest request =
                new AuthApiController.SignupRequest("testuser", "test@example.com", "password", "wrongpassword");

        ResponseEntity<?> response = authController.signup(request, session);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void dangNhapBangEmail_ThanhCong() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        User user = new User();
        user.setId(2);
        user.setUsername("learner");
        user.setEmail("learner@example.com");
        user.setPassword(encoder.encode("correct-password"));
        user.setEnabled(true);

        when(userService.findByUsername("LEARNER@example.com")).thenReturn(Optional.empty());
        when(userService.findByEmailIgnoreCase("LEARNER@example.com")).thenReturn(Optional.of(user));
        when(userService.saveUser(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ResponseEntity<?> response = authController.login(
                new AuthApiController.LoginRequest("  LEARNER@example.com  ", "correct-password"), session);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(session).setAttribute("loggedInUser", user);
    }
}
