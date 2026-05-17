package com.quickbite.menu.repository;

import com.quickbite.menu.entity.MenuCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MenuCategoryRepository extends JpaRepository<MenuCategory, Long> {

    List<MenuCategory> findByRestaurantIdAndIsActiveTrueOrderByDisplayOrderAsc(Long restaurantId);

    List<MenuCategory> findByRestaurantIdOrderByDisplayOrderAsc(Long restaurantId);

    Optional<MenuCategory> findByCategoryIdAndRestaurantId(Long categoryId, Long restaurantId);

    boolean existsByNameAndRestaurantId(String name, Long restaurantId);

    int countByRestaurantIdAndIsActiveTrue(Long restaurantId);

    @Query("SELECT c FROM MenuCategory c LEFT JOIN FETCH c.items i " +
            "WHERE c.restaurantId = :restaurantId AND c.isActive = true " +
            "AND (i IS NULL OR i.isActive = true) " +
            "ORDER BY c.displayOrder ASC")
    List<MenuCategory> findFullMenuByRestaurantId(@Param("restaurantId") Long restaurantId);
}