package com.jobtracker.controllers;

import com.jobtracker.entities.User;
import com.jobtracker.repositories.UserRepository;
import com.jobtracker.services.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final AuthService authService;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    public UserController(AuthService authService, PasswordEncoder passwordEncoder, UserRepository userRepository) {
        this.authService = authService;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
    }

    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getProfile() {
        User user = authService.getCurrentUser();
        Map<String, Object> profile = new HashMap<>();
        profile.put("id", user.getId());
        profile.put("name", user.getName());
        profile.put("email", user.getEmail());
        profile.put("avatarUrl", user.getAvatarUrl());
        profile.put("notificationsEnabled", user.getNotificationsEnabled());
        return ResponseEntity.ok(profile);
    }

    @PutMapping("/profile")
    public ResponseEntity<Map<String, Object>> updateProfile(@RequestBody Map<String, String> request) {
        User user = authService.getCurrentUser();

        if (request.containsKey("name")) {
            user.setName(request.get("name"));
        }
        if (request.containsKey("email")) {
            user.setEmail(request.get("email"));
        }
        if (request.containsKey("avatarUrl")) {
            user.setAvatarUrl(request.get("avatarUrl"));
        }

        User savedUser = userRepository.save(user);

        Map<String, Object> profile = new HashMap<>();
        profile.put("id", savedUser.getId());
        profile.put("name", savedUser.getName());
        profile.put("email", savedUser.getEmail());
        profile.put("avatarUrl", savedUser.getAvatarUrl());
        profile.put("notificationsEnabled", savedUser.getNotificationsEnabled());

        return ResponseEntity.ok(profile);
    }

    @PutMapping("/password")
    public ResponseEntity<Map<String, String>> changePassword(@RequestBody Map<String, String> request) {
        User user = authService.getCurrentUser();
        String currentPassword = request.get("currentPassword");
        String newPassword = request.get("newPassword");

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Current password is incorrect");
            return ResponseEntity.badRequest().body(error);
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Password changed successfully");
        return ResponseEntity.ok(response);
    }

    @PutMapping("/notifications")
    public ResponseEntity<Map<String, Object>> toggleNotifications(@RequestBody Map<String, Boolean> request) {
        User user = authService.getCurrentUser();
        user.setNotificationsEnabled(request.get("enabled"));
        User savedUser = userRepository.save(user);

        Map<String, Object> profile = new HashMap<>();
        profile.put("notificationsEnabled", savedUser.getNotificationsEnabled());

        return ResponseEntity.ok(profile);
    }
}
