package com.spotwise.provider.controller;

import com.spotwise.provider.client.UserClient;
import com.spotwise.provider.config.CustomUserDetails;
import com.spotwise.provider.dto.LocationUpdateRequest;
import com.spotwise.provider.dto.ProviderProfileUpdate;
import com.spotwise.provider.entity.Provider;
import com.spotwise.provider.service.ProviderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/providers")
public class ProviderController {

    @Autowired
    private ProviderService providerService;

    @Autowired
    private UserClient userClient;

    @GetMapping("/nearby")
    public ResponseEntity<Map<String, Object>> getProvidersNearby(
            @RequestParam double latitude,
            @RequestParam double longitude,
            @RequestParam(defaultValue = "5000") double maxDistance,
            @RequestParam(required = false) String skill) {

        List<Provider> providers = providerService.findNearby(latitude, longitude, maxDistance, skill);

        List<Map<String, Object>> providerMaps = providers.stream().map(p -> {
            Map<String, Object> map = new HashMap<>();
            map.put("_id", p.getId().toString());
            map.put("id", p.getId().toString());
            map.put("name", p.getName());
            map.put("email", p.getEmail());
            map.put("contactNumber", p.getContactNumber());
            map.put("skills", p.getSkills());
            map.put("status", p.getStatus());
            map.put("rating", p.getRating());

            Map<String, Object> pricing = new HashMap<>();
            pricing.put("serviceCharge", p.getServiceCharge());
            pricing.put("hourlyRate", p.getHourlyRate());
            map.put("pricing", pricing);

            if (p.getLatitude() != null && p.getLongitude() != null) {
                Map<String, Object> location = new HashMap<>();
                location.put("type", "Point");
                location.put("coordinates", new double[]{p.getLongitude(), p.getLatitude()});
                map.put("location", location);
            }

            return map;
        }).collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("count", providerMaps.size());
        response.put("providers", providerMaps);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getProfile(@AuthenticationPrincipal CustomUserDetails userDetails) {
        Provider provider = providerService.getProvider(userDetails.getId());
        return ResponseEntity.ok(mapProviderToResponse(provider));
    }

    @PutMapping("/profile")
    public ResponseEntity<Map<String, Object>> updateProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody ProviderProfileUpdate request) {
        Provider provider = providerService.updateProfile(userDetails.getId(), request);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Profile updated successfully");
        response.put("provider", mapProviderToResponse(provider));
        return ResponseEntity.ok(response);
    }

    @PutMapping("/location")
    public ResponseEntity<Map<String, Object>> updateLocation(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody LocationUpdateRequest request) {
        Provider provider = providerService.updateLocation(userDetails.getId(), request);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Location updated successfully");
        response.put("provider", mapProviderToResponse(provider));
        return ResponseEntity.ok(response);
    }

    @PutMapping("/status")
    public ResponseEntity<Map<String, Object>> updateStatus(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody Map<String, String> statusBody) {
        String status = statusBody.get("status");
        Provider provider = providerService.updateStatus(userDetails.getId(), status);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Status updated successfully");
        response.put("provider", mapProviderToResponse(provider));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getProviderById(@PathVariable UUID id) {
        Provider provider = providerService.getProvider(id);
        
        Map<String, Object> response = mapProviderToResponse(provider);

        List<Map<String, Object>> reviewList = provider.getReviews().stream().map(r -> {
            Map<String, Object> rev = new HashMap<>();
            rev.put("_id", r.getId().toString());
            rev.put("rating", r.getRating());
            rev.put("comment", r.getComment());
            rev.put("createdAt", r.getCreatedAt().format(DateTimeFormatter.ISO_DATE_TIME));
            
            Map<String, Object> seekerMap = new HashMap<>();
            seekerMap.put("_id", r.getSeekerId().toString());
            try {
                Map<String, Object> seekerDetails = userClient.getSeekerById(r.getSeekerId());
                if (seekerDetails != null) {
                    seekerMap.put("userName", seekerDetails.get("userName"));
                }
            } catch (Exception e) {
                seekerMap.put("userName", "Unknown Seeker");
            }
            rev.put("seeker", seekerMap);
            
            return rev;
        }).collect(Collectors.toList());

        response.put("reviews", reviewList);

        return ResponseEntity.ok(response);
    }

    private Map<String, Object> mapProviderToResponse(Provider p) {
        Map<String, Object> map = new HashMap<>();
        map.put("_id", p.getId().toString());
        map.put("id", p.getId().toString());
        map.put("name", p.getName());
        map.put("email", p.getEmail());
        map.put("contactNumber", p.getContactNumber());
        map.put("skills", p.getSkills());
        map.put("status", p.getStatus());
        map.put("rating", p.getRating());

        Map<String, Object> pricing = new HashMap<>();
        pricing.put("serviceCharge", p.getServiceCharge());
        pricing.put("hourlyRate", p.getHourlyRate());
        map.put("pricing", pricing);

        if (p.getLatitude() != null && p.getLongitude() != null) {
            Map<String, Object> location = new HashMap<>();
            location.put("type", "Point");
            location.put("coordinates", new double[]{p.getLongitude(), p.getLatitude()});
            map.put("location", location);
        }

        return map;
    }
}
