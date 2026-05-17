package com.quickbite.review.repository;

import com.quickbite.review.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    // ── By restaurant ─────────────────────────────────────────────────────────

    List<Review> findByRestaurantIdAndIsActiveTrueOrderByCreatedAtDesc(Long restaurantId);

    Page<Review> findByRestaurantIdAndIsActiveTrue(Long restaurantId, Pageable pageable);

    List<Review> findByRestaurantIdAndIsActiveTrueAndIsFlaggedTrue(Long restaurantId);

    @Query("SELECT AVG(r.foodRating) FROM Review r " +
            "WHERE r.restaurantId = :restaurantId AND r.isActive = true")
    Double avgFoodRatingByRestaurantId(@Param("restaurantId") Long restaurantId);

    long countByRestaurantIdAndIsActiveTrue(Long restaurantId);

    // ── By delivery agent ─────────────────────────────────────────────────────

    List<Review> findByAgentIdAndIsActiveTrueOrderByCreatedAtDesc(Long agentId);

    @Query("SELECT AVG(r.deliveryRating) FROM Review r " +
            "WHERE r.agentId = :agentId AND r.isActive = true AND r.deliveryRating IS NOT NULL")
    Double avgDeliveryRatingByAgentId(@Param("agentId") Long agentId);

    long countByAgentIdAndIsActiveTrue(Long agentId);

    // ── By customer ───────────────────────────────────────────────────────────

    List<Review> findByCustomerIdAndIsActiveTrueOrderByCreatedAtDesc(Long customerId);

    // ── By order ──────────────────────────────────────────────────────────────

    Optional<Review> findByOrderId(Long orderId);

    boolean existsByOrderId(Long orderId);

    // ── Moderation ────────────────────────────────────────────────────────────

    List<Review> findByIsFlaggedTrueAndIsActiveTrueOrderByCreatedAtAsc();

    Page<Review> findByIsActiveTrue(Pageable pageable);

    // ── Admin — all reviews ───────────────────────────────────────────────────

    Page<Review> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @Query("SELECT r FROM Review r WHERE r.isActive = true AND " +
            "(LOWER(r.comment) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Review> searchByComment(@Param("keyword") String keyword);
}