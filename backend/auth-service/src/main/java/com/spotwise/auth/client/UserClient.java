package com.spotwise.auth.client;

import com.spotwise.auth.dto.AuthResponse;
import com.spotwise.auth.dto.SeekerCredential;
import com.spotwise.auth.dto.SeekerRegisterRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "user-service", url = "http://localhost:8082")
public interface UserClient {

    @PostMapping("/internal/seekers")
    AuthResponse.SeekerResponse createSeeker(@RequestBody SeekerRegisterRequest request);

    @GetMapping("/internal/seekers/by-email")
    SeekerCredential getSeekerByEmail(@RequestParam("email") String email);
}
