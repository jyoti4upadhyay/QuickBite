package com.quickbite.restaurant.service;

import com.quickbite.restaurant.dto.request.ApprovalRequest;
import com.quickbite.restaurant.dto.request.CreateRestaurantRequest;
import com.quickbite.restaurant.dto.request.OperatingHourRequest;
import com.quickbite.restaurant.dto.request.UpdateRestaurantRequest;
import com.quickbite.restaurant.dto.response.RestaurantResponse;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

/**
 * Business contract for the Restaurant-Service.
 */
public interface RestaurantService {

    // CRUD
    @CacheEvict(value = "restaurants", allEntries = true)
    RestaurantResponse register(CreateRestaurantRequest request, Long ownerId);

    @Cacheable(value = "restaurant-by-id", key = "#id")
    RestaurantResponse getById(Long id);

    RestaurantResponse getByIdForOwner(Long id, Long ownerId);

    @CacheEvict(value = {"restaurants", "restaurant-by-id", "restaurants-by-owner"}, allEntries = true)
    RestaurantResponse update(Long id, UpdateRestaurantRequest request, Long ownerId);

    @CacheEvict(value = {"restaurants", "restaurant-by-id", "restaurants-by-owner"}, allEntries = true)
    void delete(Long id, Long ownerId);

    // Discovery customer-facing
    @Cacheable(value = "restaurants-by-city", key = "#city + '-' + #pageable.pageNumber + '-' + #pageable.pageSize")
    Page<RestaurantResponse> getByCity(String city, Pageable pageable);

    @Cacheable(value = "restaurants-by-cuisine", key = "#cuisine + '-' + #pageable.pageNumber + '-' + #pageable.pageSize")
    Page<RestaurantResponse> getByCuisine(String cuisine, Pageable pageable);

    @Cacheable(value = "restaurants-search", key = "#query + '-' + #pageable.pageNumber + '-' + #pageable.pageSize")
    Page<RestaurantResponse> search(String query, Pageable pageable);

    @Cacheable(value = "restaurants-nearby", key = "#lat + '-' + #lng + '-' + #radiusKm")
    List<RestaurantResponse> getNearby(double lat, double lng, double radiusKm);

    // Owner operations
    @Cacheable(value = "restaurants-by-owner", key = "#ownerId")
    List<RestaurantResponse> getByOwner(Long ownerId);

    @CacheEvict(value = {"restaurants", "restaurant-by-id", "restaurants-by-owner"}, allEntries = true)
    RestaurantResponse toggleOpen(Long id, Long ownerId);

    @CacheEvict(value = {"restaurants", "restaurant-by-id", "restaurants-by-owner"}, allEntries = true)
    void updateOperatingHours(Long id, Long ownerId, List<OperatingHourRequest> hours);

    // Admin operations
    @CacheEvict(value = {"restaurants", "restaurant-by-id", "restaurants-by-owner", "pending-restaurants"}, allEntries = true)
    RestaurantResponse approve(Long id, ApprovalRequest request, Long adminId);

    @Cacheable(value = "pending-restaurants")
    List<RestaurantResponse> getPendingApproval();

    @Cacheable(value = "restaurants", key = "'all-' + #pageable.pageNumber + '-' + #pageable.pageSize")
    Page<RestaurantResponse> getAll(Pageable pageable);

    // Internal
    @CacheEvict(value = {"restaurants", "restaurant-by-id"}, allEntries = true)
    void updateRating(Long restaurantId, double newRating);

    @CacheEvict(value = {"restaurants", "restaurant-by-id"}, allEntries = true)
    void addRevenue(Long restaurantId, BigDecimal amount);

    // Analytics
    @Cacheable(value = "restaurant-count-by-city")
    List<Object[]> getRestaurantCountByCity();
}