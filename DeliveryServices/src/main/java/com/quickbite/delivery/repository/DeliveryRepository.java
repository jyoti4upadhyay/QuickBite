package com.quickbite.delivery.repository;

import com.quickbite.delivery.entity.DeliveryAgent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeliveryRepository extends JpaRepository<DeliveryAgent, Long> {

    Optional<DeliveryAgent> findByUserId(Long userId);

    List<DeliveryAgent> findByIsAvailableTrueAndIsVerifiedTrueAndIsActiveTrueOrderByAvgRatingDesc();

    List<DeliveryAgent> findByIsVerifiedFalseAndIsActiveTrue();

    Optional<DeliveryAgent> findByAgentIdAndIsActiveTrue(Long agentId);

    boolean existsByUserId(Long userId);

    long countByIsAvailableTrue();
    long countByIsVerifiedTrue();

    /**
     * Haversine formula — find verified, available agents within radiusKm
     * of the given (lat, lng) point, ordered by distance ascending.
     *
     * 6371 = Earth radius in km.
     */
    @Query(value = """
            SELECT *, (
              6371 * ACOS(
                COS(RADIANS(:lat)) * COS(RADIANS(current_latitude))
                * COS(RADIANS(current_longitude) - RADIANS(:lng))
                + SIN(RADIANS(:lat)) * SIN(RADIANS(current_latitude))
              )
            ) AS distance
            FROM delivery_agents
            WHERE is_available = true
              AND is_verified  = true
              AND is_active    = true
              AND current_latitude IS NOT NULL
              AND current_longitude IS NOT NULL
            HAVING distance <= :radiusKm
            ORDER BY distance ASC
            LIMIT :limitResult
            """, nativeQuery = true)
    List<DeliveryAgent> findNearbyAvailableAgents(
            @Param("lat") Double lat,
            @Param("lng") Double lng,
            @Param("radiusKm") Double radiusKm,
            @Param("limitResult") int limit);
}
