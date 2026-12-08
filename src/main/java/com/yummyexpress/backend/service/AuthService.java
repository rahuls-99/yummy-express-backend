package com.yummyexpress.backend.service;

import com.yummyexpress.backend.dto.AuthResponse;
import com.yummyexpress.backend.dto.LoginRequest;
import com.yummyexpress.backend.dto.RegisterRequest;
import com.yummyexpress.backend.entity.User;
import com.yummyexpress.backend.repository.UserRepository;
import com.yummyexpress.backend.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        String normalizedMobile = request.getMobile().trim();

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException("Email is already registered");
        }
        if (userRepository.existsByMobile(normalizedMobile)) {
            throw new IllegalArgumentException("Mobile number is already registered");
        }

        User user = User.builder()
                .name(request.getName().trim())
                .email(normalizedEmail)
                .mobile(normalizedMobile)
                .password(passwordEncoder.encode(request.getPassword()))
                .role("ROLE_USER")
                .build();

        User savedUser = userRepository.save(user);
        String token = jwtService.generateToken(savedUser);

        return buildAuthResponse(savedUser, token);
    }

    public AuthResponse login(LoginRequest request) {
        String input = request.getIdentifier().trim();

        User user;
        if (input.matches("^[0-9]{10}$")) {
            user = userRepository.findByMobile(input)
                    .orElseThrow(() -> new IllegalArgumentException("Invalid mobile number or password"));
        } else {
            user = userRepository.findByEmail(input.toLowerCase())
                    .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        String token = jwtService.generateToken(user);
        return buildAuthResponse(user, token);
    }

    private AuthResponse buildAuthResponse(User user, String token) {
        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .mobile(user.getMobile())
                .role(user.getRole())
                .build();
    }
}
