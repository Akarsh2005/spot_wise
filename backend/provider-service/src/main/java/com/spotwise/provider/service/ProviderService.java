package com.spotwise.provider.service;

import com.spotwise.provider.dto.LocationUpdateRequest;
import com.spotwise.provider.dto.ProviderProfileUpdate;
import com.spotwise.provider.dto.ProviderRegisterRequest;
import com.spotwise.provider.dto.ReviewSubmitRequest;
import com.spotwise.provider.entity.Provider;
import com.spotwise.provider.entity.ProviderReview;
import com.spotwise.provider.repository.ProviderRepository;
import com.spotwise.provider.repository.ProviderReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ProviderService {

    @Autowired
    private ProviderRepository providerRepository;

    @Autowired
    private ProviderReviewRepository providerReviewRepository;

    @Transactional
    @CacheEvict(value = {"providers", "nearby_providers"}, allEntries = true)
    public Provider createProvider(ProviderRegisterRequest request) {
        if (providerRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Provider already exists");
        }

        Provider provider = new Provider();
        provider.setName(request.getName());
        provider.setEmail(request.getEmail());
        provider.setContactNumber(request.getContactNumber());
        provider.setPassword(request.getPassword()); // Hashed by Auth Service
        provider.setSkills(request.getSkills());
        provider.setServiceCharge(request.getServiceCharge());
        provider.setHourlyRate(request.getHourlyRate());
        provider.setStatus("online");
        provider.setLatitude(0.0);
        provider.setLongitude(0.0);

        return providerRepository.save(provider);
    }

    @Cacheable(value = "providers", key = "#id")
    public Provider getProvider(UUID id) {
        return providerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Provider not found"));
    }

    @Cacheable(value = "providers", key = "#email")
    public Provider getByEmail(String email) {
        return providerRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Provider not found"));
    }

    @Transactional
    @CacheEvict(value = {"providers", "nearby_providers"}, allEntries = true)
    public Provider updateProfile(UUID id, ProviderProfileUpdate request) {
        Provider provider = getProvider(id);
        provider.setName(request.getName());
        provider.setContactNumber(request.getContactNumber());
        provider.setSkills(request.getSkills());
        provider.setServiceCharge(request.getServiceCharge());
        provider.setHourlyRate(request.getHourlyRate());
        return providerRepository.save(provider);
    }

    @Transactional
    @CacheEvict(value = {"providers", "nearby_providers"}, allEntries = true)
    public Provider updateLocation(UUID id, LocationUpdateRequest request) {
        Provider provider = getProvider(id);
        provider.setLatitude(request.getLatitude());
        provider.setLongitude(request.getLongitude());
        return providerRepository.save(provider);
    }

    @Transactional
    @CacheEvict(value = {"providers", "nearby_providers"}, allEntries = true)
    public Provider updateStatus(UUID id, String status) {
        Provider provider = getProvider(id);
        if (!"online".equalsIgnoreCase(status) && !"offline".equalsIgnoreCase(status)) {
            throw new IllegalArgumentException("Invalid status. Must be online or offline");
        }
        provider.setStatus(status.toLowerCase());
        return providerRepository.save(provider);
    }

    @Cacheable(value = "nearby_providers", key = "{#latitude, #longitude, #maxDistance, #skill}")
    public List<Provider> findNearby(double latitude, double longitude, double maxDistance, String skill) {
        if (skill != null && !skill.trim().isEmpty()) {
            return providerRepository.findNearbyWithSkill(latitude, longitude, maxDistance, skill.trim());
        }
        return providerRepository.findNearby(latitude, longitude, maxDistance);
    }

    @Transactional
    @CacheEvict(value = {"providers", "nearby_providers"}, allEntries = true)
    public void submitReview(ReviewSubmitRequest request) {
        Provider provider = getProvider(request.getProviderId());

        ProviderReview review = new ProviderReview();
        review.setProvider(provider);
        review.setSeekerId(request.getSeekerId());
        review.setBookingId(request.getBookingId());
        review.setRating(request.getRating());
        review.setComment(request.getReview());

        providerReviewRepository.save(review);

        // Recalculate average rating
        provider.getReviews().add(review);
        provider.updateRating();
        providerRepository.save(provider);
    }
}
