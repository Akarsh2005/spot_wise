package com.spotwise.booking.repository;

import com.spotwise.booking.entity.Booking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface BookingRepository extends JpaRepository<Booking, UUID> {
    Page<Booking> findBySeekerId(UUID seekerId, Pageable pageable);
    Page<Booking> findBySeekerIdAndStatus(UUID seekerId, String status, Pageable pageable);
    Page<Booking> findByProviderId(UUID providerId, Pageable pageable);
    Page<Booking> findByProviderIdAndStatus(UUID providerId, String status, Pageable pageable);
}
