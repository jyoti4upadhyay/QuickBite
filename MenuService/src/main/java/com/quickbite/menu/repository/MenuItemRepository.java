package com.quickbite.menu.repository;

import com.quickbite.menu.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

    List<MenuItem> findByRestaurantIdAndIsActiveTrueOrderByNameAsc(Long restaurantId);

    List<MenuItem> findByCategoryCategoryIdAndIsActiveTrueOrderByNameAsc(Long categoryId);

    List<MenuItem> findByRestaurantIdAndIsVegTrueAndIsActiveTrueOrderByNameAsc(Long restaurantId);

    List<MenuItem> findByRestaurantIdAndIsAvailableTrueAndIsActiveTrueOrderByNameAsc(Long restaurantId);

    @Query("SELECT i FROM MenuItem i WHERE i.restaurantId = :restaurantId " +
            "AND i.isActive = true " +
            "AND (LOWER(i.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(i.description) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(i.tags) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<MenuItem> searchByKeyword(@Param("restaurantId") Long restaurantId,
                                   @Param("keyword") String keyword);

    @Query("SELECT i FROM MenuItem i WHERE i.isActive = true " +
            "AND (LOWER(i.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(i.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<MenuItem> searchAllByKeyword(@Param("keyword") String keyword);

    List<MenuItem> findByRestaurantIdAndPriceLessThanEqualAndIsActiveTrueOrderByPriceAsc(
            Long restaurantId, BigDecimal maxPrice);

    int countByRestaurantIdAndIsActiveTrue(Long restaurantId);

    Optional<MenuItem> findByItemIdAndIsActiveTrue(Long itemId);

    @Query("SELECT i FROM MenuItem i WHERE i.restaurantId = :restaurantId " +
            "AND i.isVeg = :isVeg AND i.isActive = true AND i.isAvailable = true " +
            "ORDER BY i.name ASC")
    List<MenuItem> findByRestaurantIdAndVegFilter(@Param("restaurantId") Long restaurantId,
                                                  @Param("isVeg") Boolean isVeg);

    boolean existsByItemIdAndRestaurantId(Long itemId, Long restaurantId);
}