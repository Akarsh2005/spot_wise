package com.spotwise.provider.repository;

import com.spotwise.provider.entity.ProviderReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ProviderReviewRepository extends JpaRepository<ProviderReview, UUID> {
}
