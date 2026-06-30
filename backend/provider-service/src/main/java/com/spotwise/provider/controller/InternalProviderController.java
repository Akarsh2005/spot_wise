package com.spotwise.provider.controller;

import com.spotwise.provider.dto.ProviderCredential;
import com.spotwise.provider.dto.ProviderRegisterRequest;
import com.spotwise.provider.dto.ReviewSubmitRequest;
import com.spotwise.provider.entity.Provider;
import com.spotwise.provider.service.ProviderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/internal/providers")
public class InternalProviderController {

    @Autowired
    private ProviderService providerService;

    @PostMapping("")
    public ResponseEntity<Map<String, Object>> createProvider(@RequestBody ProviderRegisterRequest request) {
        Provider provider = providerService.createProvider(request);
        
        Map<String, Object> response = new HashMap<>();
        response.put("id", provider.getId());
        response.put("name", provider.getName());
        response.put("email", provider.getEmail());
        response.put("contactNumber", provider.getContactNumber());
        response.put("skills", provider.getSkills());
        response.put("role", provider.getRole());
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/by-email")
    public ResponseEntity<ProviderCredential> getProviderByEmail(@RequestParam("email") String email) {
        Provider provider = providerService.getByEmail(email);
        ProviderCredential credential = new ProviderCredential(
                provider.getId(),
                provider.getName(),
                provider.getEmail(),
                provider.getPassword(),
                provider.getContactNumber(),
                provider.getSkills(),
                provider.getRole()
        );
        return ResponseEntity.ok(credential);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getProviderById(@PathVariable UUID id) {
        Provider provider = providerService.getProvider(id);
        
        Map<String, Object> response = new HashMap<>();
        response.put("id", provider.getId());
        response.put("name", provider.getName());
        response.put("email", provider.getEmail());
        response.put("contactNumber", provider.getContactNumber());
        response.put("skills", provider.getSkills());
        response.put("role", provider.getRole());
        response.put("latitude", provider.getLatitude());
        response.put("longitude", provider.getLongitude());
        response.put("status", provider.getStatus());
        response.put("serviceCharge", provider.getServiceCharge());
        response.put("hourlyRate", provider.getHourlyRate());
        response.put("rating", provider.getRating());
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/reviews")
    public ResponseEntity<Map<String, String>> submitReview(@RequestBody ReviewSubmitRequest request) {
        providerService.submitReview(request);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Review submitted");
        return ResponseEntity.ok(response);
    }
}
