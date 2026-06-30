package com.spotwise.user.controller;

import com.spotwise.user.dto.SeekerCredential;
import com.spotwise.user.dto.SeekerRegisterRequest;
import com.spotwise.user.entity.Seeker;
import com.spotwise.user.service.SeekerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/internal/seekers")
public class InternalUserController {

    @Autowired
    private SeekerService seekerService;

    @PostMapping("")
    public ResponseEntity<Map<String, Object>> createSeeker(@RequestBody SeekerRegisterRequest request) {
        Seeker seeker = seekerService.createSeeker(request);
        
        Map<String, Object> response = new HashMap<>();
        response.put("id", seeker.getId());
        response.put("userName", seeker.getUserName());
        response.put("email", seeker.getEmail());
        response.put("contactNumber", seeker.getContactNumber());
        response.put("role", seeker.getRole());
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/by-email")
    public ResponseEntity<SeekerCredential> getSeekerByEmail(@RequestParam("email") String email) {
        Seeker seeker = seekerService.getByEmail(email);
        SeekerCredential credential = new SeekerCredential(
                seeker.getId(),
                seeker.getUserName(),
                seeker.getEmail(),
                seeker.getPassword(),
                seeker.getContactNumber(),
                seeker.getRole()
        );
        return ResponseEntity.ok(credential);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getSeekerById(@PathVariable UUID id) {
        Seeker seeker = seekerService.getProfile(id);
        
        Map<String, Object> response = new HashMap<>();
        response.put("id", seeker.getId());
        response.put("userName", seeker.getUserName());
        response.put("email", seeker.getEmail());
        response.put("contactNumber", seeker.getContactNumber());
        response.put("role", seeker.getRole());
        response.put("latitude", seeker.getLatitude());
        response.put("longitude", seeker.getLongitude());
        response.put("locationSet", seeker.isLocationSet());
        
        return ResponseEntity.ok(response);
    }
}
