package com.edumate.backend.controller;

import com.edumate.backend.dto.ChangePasswordRequest;
import com.edumate.backend.dto.UpdateProfileRequest;
import com.edumate.backend.entity.Activity;
import com.edumate.backend.entity.User;
import com.edumate.backend.repository.ActivityRepository;
import com.edumate.backend.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;
    private final ActivityRepository activityRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile() {
        User user = getCurrentUser();
        return ResponseEntity.ok(Map.of(
            "id", user.getId(),
            "firstName", user.getFirstName(),
            "lastName", user.getLastName(),
            "email", user.getEmail(),
            "role", user.getRole(),
            "profilePicture", user.getProfilePicture() == null ? "" : user.getProfilePicture(),
            "xpPoints", user.getXpPoints() != null ? user.getXpPoints() : 0,
            "level", user.getLevel() != null ? user.getLevel() : 1
        ));
    }

    @PatchMapping("/profile")
    public ResponseEntity<?> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        User user = getCurrentUser();

        // Check if email already in use by another user
        if (!user.getEmail().equalsIgnoreCase(request.getEmail()) && userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Email is already in use by another account"));
        }

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setProfilePicture(request.getProfilePicture());

        userRepository.save(user);

        // Log activity
        Activity activity = Activity.builder()
            .userId(user.getId())
            .description("Profile information updated")
            .timestamp(LocalDateTime.now())
            .build();
        activityRepository.save(activity);

        return ResponseEntity.ok(Map.of(
            "id", user.getId(),
            "firstName", user.getFirstName(),
            "lastName", user.getLastName(),
            "email", user.getEmail(),
            "role", user.getRole(),
            "profilePicture", user.getProfilePicture() == null ? "" : user.getProfilePicture(),
            "message", "Profile updated successfully"
        ));
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        User user = getCurrentUser();

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Incorrect current password"));
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // Log activity
        Activity activity = Activity.builder()
            .userId(user.getId())
            .description("Password changed")
            .timestamp(LocalDateTime.now())
            .build();
        activityRepository.save(activity);

        return ResponseEntity.ok(Map.of("message", "Password changed successfully"));
    }

    @GetMapping("/activities")
    public ResponseEntity<List<Activity>> getActivities() {
        User user = getCurrentUser();
        List<Activity> activities = activityRepository.findByUserIdOrderByTimestampDesc(user.getId());
        return ResponseEntity.ok(activities);
    }

    @DeleteMapping
    @Transactional
    public ResponseEntity<?> deleteAccount() {
        User user = getCurrentUser();

        // Delete activities first to maintain database references cleanly
        activityRepository.deleteByUserId(user.getId());
        userRepository.delete(user);

        return ResponseEntity.ok(Map.of("message", "Account deleted successfully"));
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
    }
}
