package com.spotwise.user.controller;

import com.spotwise.user.config.CustomUserDetails;
import com.spotwise.user.dto.LocationUpdateRequest;
import com.spotwise.user.dto.SeekerProfileUpdate;
import com.spotwise.user.entity.Seeker;
import com.spotwise.user.service.SeekerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/seekers")
public class SeekerController {

    @Autowired
    private SeekerService seekerService;

    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getProfile(@AuthenticationPrincipal CustomUserDetails userDetails) {
        Seeker seeker = seekerService.getProfile(userDetails.getId());
        return ResponseEntity.ok(mapSeekerToResponse(seeker));
    }

    @PutMapping("/profile")
    public ResponseEntity<Map<String, Object>> updateProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody SeekerProfileUpdate request) {
        Seeker seeker = seekerService.updateProfile(userDetails.getId(), request);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Profile updated successfully");
        response.put("seeker", mapSeekerToResponse(seeker));
        return ResponseEntity.ok(response);
    }

    @PutMapping("/location")
    public ResponseEntity<Map<String, Object>> updateLocation(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody LocationUpdateRequest request) {
        Seeker seeker = seekerService.updateLocation(userDetails.getId(), request);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Location updated successfully");
        response.put("seeker", mapSeekerToResponse(seeker));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/saved/{providerId}")
    public ResponseEntity<Map<String, Object>> addSavedProvider(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID providerId) {
        List<UUID> savedList = seekerService.addSavedProvider(userDetails.getId(), providerId);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Provider saved");
        response.put("savedProviders", savedList.stream().map(UUID::toString).collect(Collectors.toList()));
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/saved/{providerId}")
    public ResponseEntity<Map<String, Object>> removeSavedProvider(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID providerId) {
        List<UUID> savedList = seekerService.removeSavedProvider(userDetails.getId(), providerId);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Provider removed from saved list");
        response.put("savedProviders", savedList.stream().map(UUID::toString).collect(Collectors.toList()));
        return ResponseEntity.ok(response);
    }

    private Map<String, Object> mapSeekerToResponse(Seeker seeker) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", seeker.getId().toString());
        map.put("userName", seeker.getUserName());
        map.put("email", seeker.getEmail());
        map.put("contactNumber", seeker.getContactNumber());
        map.put("role", seeker.getRole());
        map.put("locationSet", seeker.isLocationSet());
        if (seeker.isLocationSet() && seeker.getLatitude() != null && seeker.getLongitude() != null) {
            Map<String, Object> location = new HashMap<>();
            location.put("type", "Point");
            location.put("coordinates", new double[]{seeker.getLongitude(), seeker.getLatitude()});
            map.put("location", location);
        }
        map.put("savedProviders", seeker.getSavedProviders().stream().map(UUID::toString).collect(Collectors.toList()));
        return map;
    }
}
