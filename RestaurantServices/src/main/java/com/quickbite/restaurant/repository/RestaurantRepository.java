package com.quickbite.restaurant.repository;

import com.quickbite.restaurant.entity.Restaurant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    List<Restaurant> findByOwnerId(Long ownerId);

    Optional<Restaurant> findByIdAndOwnerId(Long id, Long ownerId);

    Page<Restaurant> findByCityAndIsApprovedTrueAndIsOpenTrueAndIsActiveTrue(
            String city,
            Pageable pageable
    );

    List<Restaurant> findByIsApprovedTrueAndIsOpenTrueAndIsActiveTrue();

    List<Restaurant> findByIsApprovedFalse();

    @Query("SELECT r FROM Restaurant r WHERE r.isApproved = true AND r.isOpen = true " +
            "AND r.isActive = true AND LOWER(r.cuisineTypes) LIKE LOWER(CONCAT('%', :cuisine, '%'))")
    Page<Restaurant> findByCuisineApprovedOpen(
            @Param("cuisine") String cuisine,
            Pageable pageable
    );

    @Query("SELECT r FROM Restaurant r WHERE r.isApproved = true AND r.isActive = true " +
            "AND (LOWER(r.name) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(r.description) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(r.cuisineTypes) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<Restaurant> searchApproved(
            @Param("query") String query,
            Pageable pageable
    );

    @Query(value = """
        SELECT r.*,
               (6371 * acos(
                   cos(radians(:lat)) * cos(radians(r.latitude))
                   * cos(radians(r.longitude) - radians(:lng))
                   + sin(radians(:lat)) * sin(radians(r.latitude))
               )) AS distance_km
        FROM restaurants r
        WHERE r.is_approved = 1
          AND r.is_open = 1
          AND r.is_active = 1
          AND (6371 * acos(
                   cos(radians(:lat)) * cos(radians(r.latitude))
                   * cos(radians(r.longitude) - radians(:lng))
                   + sin(radians(:lat)) * sin(radians(r.latitude))
               )) <= :radiusKm
        ORDER BY distance_km ASC
        LIMIT :limit OFFSET :offset
        """, nativeQuery = true)
    List<Object[]> findNearbyRaw(
            @Param("lat") double lat,
            @Param("lng") double lng,
            @Param("radiusKm") double radiusKm,
            @Param("limit") int limit,
            @Param("offset") int offset
    );

    @Query("""
        SELECT r FROM Restaurant r
        WHERE r.isApproved = true AND r.isOpen = true AND r.isActive = true
          AND (6371 * acos(
               cos(radians(:lat)) * cos(radians(r.latitude))
               * cos(radians(r.longitude) - radians(:lng))
               + sin(radians(:lat)) * sin(radians(r.latitude))
               )) <= :radiusKm
        ORDER BY r.avgRating DESC
        """)
    List<Restaurant> findNearby(
            @Param("lat") double lat,
            @Param("lng") double lng,
            @Param("radiusKm") double radiusKm
    );

    List<Restaurant> findByIsApproved(Boolean isApproved);

    Page<Restaurant> findAllByIsActive(Boolean isActive, Pageable pageable);

    long countByCity(String city);

    long countByIsApprovedTrue();

    @Query("SELECT r.city, COUNT(r) FROM Restaurant r WHERE r.isApproved = true GROUP BY r.city ORDER BY COUNT(r) DESC")
    List<Object[]> countByCity();

    @Modifying
    @Query("UPDATE Restaurant r SET r.avgRating = :rating, r.totalRatings = r.totalRatings + 1 WHERE r.id = :id")
    void updateAvgRating(
            @Param("id") Long id,
            @Param("rating") Double rating
    );

    @Modifying
    @Query("UPDATE Restaurant r SET r.isOpen = :isOpen WHERE r.id = :id AND r.ownerId = :ownerId")
    int toggleOpenStatus(
            @Param("id") Long id,
            @Param("ownerId") Long ownerId,
            @Param("isOpen") Boolean isOpen
    );
}