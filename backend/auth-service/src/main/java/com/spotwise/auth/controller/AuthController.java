package com.spotwise.auth.controller;

import com.spotwise.auth.client.ProviderClient;
import com.spotwise.auth.client.UserClient;
import com.spotwise.auth.config.JwtUtil;
import com.spotwise.auth.dto.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthController {

    @Autowired
    private UserClient userClient;

    @Autowired
    private ProviderClient providerClient;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/seekers/register")
    public ResponseEntity<AuthResponse> registerSeeker(@Valid @RequestBody SeekerRegisterRequest request) {
        // Hash password before sending to User Service
        request.setPassword(passwordEncoder.encode(request.getPassword()));
        AuthResponse.SeekerResponse seeker = userClient.createSeeker(request);

        String token = jwtUtil.generateToken(seeker.getId(), seeker.getRole(), seeker.getEmail());
        return ResponseEntity.status(HttpStatus.CREATED).body(new AuthResponse("Seeker registered successfully", token, seeker));
    }

    @PostMapping("/seekers/login")
    public ResponseEntity<AuthResponse> loginSeeker(@Valid @RequestBody LoginRequest request) {
        SeekerCredential credential = userClient.getSeekerByEmail(request.getEmail());
        if (credential == null || !passwordEncoder.matches(request.getPassword(), credential.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        String token = jwtUtil.generateToken(credential.getId(), credential.getRole(), credential.getEmail());
        AuthResponse.SeekerResponse seeker = new AuthResponse.SeekerResponse(
                credential.getId(), credential.getUserName(), credential.getEmail(), credential.getContactNumber(), credential.getRole()
        );
        return ResponseEntity.ok(new AuthResponse("Login successful", token, seeker));
    }

    @PostMapping("/providers/register")
    public ResponseEntity<AuthResponse> registerProvider(@Valid @RequestBody ProviderRegisterRequest request) {
        // Hash password before sending to Provider Service
        request.setPassword(passwordEncoder.encode(request.getPassword()));
        AuthResponse.ProviderResponse provider = providerClient.createProvider(request);

        String token = jwtUtil.generateToken(provider.getId(), provider.getRole(), provider.getEmail());
        return ResponseEntity.status(HttpStatus.CREATED).body(new AuthResponse("Provider registered successfully.", token, provider));
    }

    @PostMapping("/providers/login")
    public ResponseEntity<AuthResponse> loginProvider(@Valid @RequestBody LoginRequest request) {
        ProviderCredential credential = providerClient.getProviderByEmail(request.getEmail());
        if (credential == null || !passwordEncoder.matches(request.getPassword(), credential.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        String token = jwtUtil.generateToken(credential.getId(), credential.getRole(), credential.getEmail());
        AuthResponse.ProviderResponse provider = new AuthResponse.ProviderResponse(
                credential.getId(), credential.getName(), credential.getEmail(), credential.getContactNumber(),
                credential.getSkills(), credential.getRole()
        );
        return ResponseEntity.ok(new AuthResponse("Login successful", token, provider));
    }
}
