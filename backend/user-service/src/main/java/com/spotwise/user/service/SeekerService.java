package com.spotwise.user.service;

import com.spotwise.user.dto.LocationUpdateRequest;
import com.spotwise.user.dto.SeekerProfileUpdate;
import com.spotwise.user.dto.SeekerRegisterRequest;
import com.spotwise.user.entity.Seeker;
import com.spotwise.user.repository.SeekerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class SeekerService {

    @Autowired
    private SeekerRepository seekerRepository;

    @Transactional
    @CacheEvict(value = "seekers", allEntries = true)
    public Seeker createSeeker(SeekerRegisterRequest request) {
        if (seekerRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("User already exists");
        }

        Seeker seeker = new Seeker();
        seeker.setUserName(request.getUserName());
        seeker.setEmail(request.getEmail());
        seeker.setContactNumber(request.getContactNumber());
        seeker.setPassword(request.getPassword()); // Handled (already hashed) by Auth Service
        seeker.setRole("seeker");

        return seekerRepository.save(seeker);
    }

    @Cacheable(value = "seekers", key = "#id")
    public Seeker getProfile(UUID id) {
        return seekerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Seeker not found"));
    }

    @Cacheable(value = "seekers", key = "#email")
    public Seeker getByEmail(String email) {
        return seekerRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Seeker not found"));
    }

    @Transactional
    @CacheEvict(value = "seekers", allEntries = true)
    public Seeker updateProfile(UUID id, SeekerProfileUpdate request) {
        Seeker seeker = getProfile(id);
        seeker.setUserName(request.getUserName());
        seeker.setContactNumber(request.getContactNumber());
        return seekerRepository.save(seeker);
    }

    @Transactional
    @CacheEvict(value = "seekers", allEntries = true)
    public Seeker updateLocation(UUID id, LocationUpdateRequest request) {
        Seeker seeker = getProfile(id);
        seeker.setLatitude(request.getLatitude());
        seeker.setLongitude(request.getLongitude());
        seeker.setLocationSet(true);
        return seekerRepository.save(seeker);
    }

    @Transactional
    @CacheEvict(value = "seekers", allEntries = true)
    public List<UUID> addSavedProvider(UUID id, UUID providerId) {
        Seeker seeker = getProfile(id);
        if (!seeker.getSavedProviders().contains(providerId)) {
            seeker.getSavedProviders().add(providerId);
            seekerRepository.save(seeker);
        }
        return seeker.getSavedProviders();
    }

    @Transactional
    @CacheEvict(value = "seekers", allEntries = true)
    public List<UUID> removeSavedProvider(UUID id, UUID providerId) {
        Seeker seeker = getProfile(id);
        if (seeker.getSavedProviders().contains(providerId)) {
            seeker.getSavedProviders().remove(providerId);
            seekerRepository.save(seeker);
        }
        return seeker.getSavedProviders();
    }
}
