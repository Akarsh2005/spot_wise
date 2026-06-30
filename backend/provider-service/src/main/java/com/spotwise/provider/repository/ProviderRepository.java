package com.spotwise.provider.repository;

import com.spotwise.provider.entity.Provider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProviderRepository extends JpaRepository<Provider, UUID> {
    Optional<Provider> findByEmail(String email);

    @Query(value = "SELECT DISTINCT p.* FROM providers p WHERE p.status = 'online' AND " +
           "(6371000 * acos(cos(radians(:latitude)) * cos(radians(p.latitude)) * cos(radians(p.longitude) - radians(:longitude)) + sin(radians(:latitude)) * sin(radians(p.latitude)))) <= :distance", nativeQuery = true)
    List<Provider> findNearby(@Param("latitude") double latitude, @Param("longitude") double longitude, @Param("distance") double distance);

    @Query(value = "SELECT DISTINCT p.* FROM providers p JOIN provider_skills s ON p.id = s.provider_id WHERE p.status = 'online' AND " +
           "(6371000 * acos(cos(radians(:latitude)) * cos(radians(p.latitude)) * cos(radians(p.longitude) - radians(:longitude)) + sin(radians(:latitude)) * sin(radians(p.latitude)))) <= :distance " +
           "AND LOWER(s.skill) LIKE LOWER(CONCAT('%', :skill, '%'))", nativeQuery = true)
    List<Provider> findNearbyWithSkill(@Param("latitude") double latitude, @Param("longitude") double longitude, @Param("distance") double distance, @Param("skill") String skill);
}
