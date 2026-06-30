package com.spotwise.user.repository;

import com.spotwise.user.entity.Seeker;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface SeekerRepository extends JpaRepository<Seeker, UUID> {
    Optional<Seeker> findByEmail(String email);
}
