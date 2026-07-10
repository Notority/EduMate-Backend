package com.edumate.backend.service;

import com.edumate.backend.dto.AuthResponse;
import com.edumate.backend.dto.LoginRequest;
import com.edumate.backend.dto.RegisterRequest;
import com.edumate.backend.entity.Role;
import com.edumate.backend.entity.User;
import com.edumate.backend.entity.Activity;
import com.edumate.backend.repository.UserRepository;
import com.edumate.backend.repository.ActivityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final ActivityRepository activityRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already in use");
        }

        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.STUDENT);

        userRepository.save(user);

        // Log registration activity
        Activity activity = Activity.builder()
            .userId(user.getId())
            .description("Account registered")
            .timestamp(LocalDateTime.now())
            .build();
        activityRepository.save(activity);

        String accessToken = jwtService.generateToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        return buildAuthResponse(user, accessToken, refreshToken);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                request.getEmail(),
                request.getPassword()
            )
        );

        User user = userRepository.findByEmail(request.getEmail()).orElseThrow();

        // Log login activity
        Activity activity = Activity.builder()
            .userId(user.getId())
            .description("Logged in")
            .timestamp(LocalDateTime.now())
            .build();
        activityRepository.save(activity);

        String accessToken = jwtService.generateToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        return buildAuthResponse(user, accessToken, refreshToken);
    }

    private AuthResponse buildAuthResponse(User user, String accessToken, String refreshToken) {
        return new AuthResponse(
            accessToken, refreshToken, user.getId(),
            user.getFirstName(), user.getLastName(),
            user.getEmail(), user.getRole(),
            user.getProfilePicture(),
            user.getXpPoints() != null ? user.getXpPoints() : 0,
            user.getLevel() != null ? user.getLevel() : 1
        );
    }
}
