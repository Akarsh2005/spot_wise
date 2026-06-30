package com.spotwise.notification.repository;

import com.spotwise.notification.entity.Chat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ChatRepository extends JpaRepository<Chat, UUID> {
    Optional<Chat> findByBookingId(UUID bookingId);
    List<Chat> findBySeekerIdOrProviderId(UUID seekerId, UUID providerId);
}
