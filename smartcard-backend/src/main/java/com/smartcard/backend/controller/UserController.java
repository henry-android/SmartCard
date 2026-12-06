package com.smartcard.backend.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.smartcard.backend.entity.User;
import com.smartcard.backend.service.UserService;

import com.smartcard.backend.dto.EditProfileRequest;
import com.smartcard.backend.dto.ChangePasswordRequest;
import com.smartcard.backend.service.PasswordResetService;
import com.smartcard.backend.dto.ForgotPasswordRequest;
import com.smartcard.backend.dto.ApiDtos.UserCreateRequest;
import com.smartcard.backend.dto.ApiDtos.UserResponse;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import jakarta.servlet.http.HttpSession;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {
    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private PasswordResetService passwordResetService;

    //private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @GetMapping
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers().stream().map(UserResponse::from).toList();
    }

    @GetMapping("/{id}")
    public Optional<UserResponse> getUserById(@PathVariable Integer id) {
        return userService.findById(id).map(UserResponse::from);
    }

    @PostMapping
    public UserResponse createUser(@Valid @RequestBody UserCreateRequest request) {
        User user = new User();
        user.setUsername(request.username().trim());
        user.setEmail(request.email().trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setEnabled(true);
        return UserResponse.from(userService.saveUser(user));
    }

    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable Integer id) {
        userService.deleteUser(id);
    }

    // Chỉnh sửa hồ sơ
    @PutMapping("/profile")
    public ResponseEntity<?> editProfile(@RequestParam Integer userId, @Valid @RequestBody EditProfileRequest req, HttpSession session) {
        User user = userService.findById(userId).orElse(null);
        if (user == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        user.setUsername(req.getUsername());
        user.setEmail(req.getEmail());
        user.setAvatarUrl(req.getAvatarUrl());
        userService.saveUser(user);
        Object logged = session.getAttribute("loggedInUser");
        if (logged instanceof User sessionUser && user.getId().equals(sessionUser.getId())) {
            session.setAttribute("loggedInUser", user);
        }
        return ResponseEntity.ok(Map.of(
                "id", user.getId(),
                "username", user.getUsername(),
                "displayName", user.getDisplayName() == null || user.getDisplayName().isBlank()
                        ? user.getUsername() : user.getDisplayName(),
                "email", user.getEmail() == null ? "" : user.getEmail(),
                "avatarUrl", user.getAvatarUrl() == null ? "" : user.getAvatarUrl(),
                "message", "Cập nhật hồ sơ thành công"
        ));
    }

    // Gửi OTP về email để xác nhận đổi mật khẩu
    @PostMapping("/send-otp")
    public ResponseEntity<?> sendOtp(@RequestParam String email) {
        if (email == null || email.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Vui lòng nhập email."));
        }
        passwordResetService.requestReset(email.trim().toLowerCase());
        return ResponseEntity.ok(Map.of("message", "Nếu email tồn tại, mã xác nhận sẽ được gửi."));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        if (request == null || request.email() == null || request.email().isBlank()
                || request.otp() == null || request.otp().isBlank()
                || request.newPassword() == null || request.newPassword().length() < 8) {
            return ResponseEntity.badRequest().body(Map.of("message", "Thông tin chưa hợp lệ. Mật khẩu cần ít nhất 8 ký tự."));
        }
        boolean reset = passwordResetService.resetPassword(
                request.email().trim().toLowerCase(), request.otp().trim(), request.newPassword());
        if (!reset) {
            return ResponseEntity.badRequest().body(Map.of("message", "Mã xác nhận không hợp lệ hoặc đã hết hạn."));
        }
        return ResponseEntity.ok(Map.of("message", "Đặt lại mật khẩu thành công. Vui lòng đăng nhập."));
    }

    // Đổi mật khẩu với xác thực OTP
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@Valid @RequestBody ChangePasswordRequest req) {
        User user = userService.findByEmailIgnoreCase(req.getEmail()).orElse(null);
        if (user == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        if (user.getPassword() == null || !matchesPassword(req.getCurrentPassword(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Mật khẩu hiện tại không đúng");
        }
        boolean reset = passwordResetService.resetPassword(
                req.getEmail().trim().toLowerCase(), req.getOtp(), req.getNewPassword());
        if (!reset) return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("OTP không hợp lệ hoặc đã hết hạn");
        return ResponseEntity.ok("Đổi mật khẩu thành công");
    }

    private boolean matchesPassword(String rawPassword, String storedPassword) {
        if (storedPassword.matches("^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$")) {
            return passwordEncoder.matches(rawPassword, storedPassword);
        }
        return rawPassword.equals(storedPassword);
    }
    
} 
