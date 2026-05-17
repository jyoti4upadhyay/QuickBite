package com.quickbite.restaurant.repository;

import com.quickbite.restaurant.entity.OperatingHour;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.util.List;

@Repository
public interface OperatingHourRepository extends JpaRepository<OperatingHour, Long> {

    List<OperatingHour> findByRestaurantId(Long restaurantId);

    List<OperatingHour> findByRestaurantIdAndDayOfWeek(Long restaurantId, DayOfWeek day);

    @Modifying
    @Query("DELETE FROM OperatingHour oh WHERE oh.restaurant.id = :restaurantId")
    void deleteByRestaurantId(@Param("restaurantId") Long restaurantId);
}