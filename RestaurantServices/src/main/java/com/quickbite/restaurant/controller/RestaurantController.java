package com.quickbite.restaurant.controller;

import com.quickbite.restaurant.entity.Restaurant;
import com.quickbite.restaurant.repository.RestaurantRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/restaurants")
@CrossOrigin("*")
public class RestaurantController {

    private final RestaurantRepository restaurantRepository;

    public RestaurantController(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    @GetMapping
    public ResponseEntity<List<Restaurant>> getAllRestaurants() {
        return ResponseEntity.ok(restaurantRepository.findAll());
    }

    @GetMapping("/approved")
    public ResponseEntity<List<Restaurant>> getApprovedRestaurants() {
        return ResponseEntity.ok(
                restaurantRepository.findByIsApprovedTrueAndIsOpenTrueAndIsActiveTrue()
        );
    }

    @GetMapping("/pending")
    public ResponseEntity<List<Restaurant>> getPendingRestaurants() {
        return ResponseEntity.ok(restaurantRepository.findByIsApprovedFalse());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Restaurant> getRestaurantById(@PathVariable Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        if (!Boolean.TRUE.equals(restaurant.getIsApproved())) {
            throw new RuntimeException("Restaurant is waiting for admin approval");
        }

        return ResponseEntity.ok(restaurant);
    }

    @PostMapping
    public ResponseEntity<Restaurant> createRestaurant(@RequestBody Restaurant restaurant) {
        restaurant.setIsApproved(false);
        restaurant.setApproved(false);
        restaurant.setIsOpen(false);
        restaurant.setIsActive(true);

        Restaurant saved = restaurantRepository.save(restaurant);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Restaurant> updateRestaurant(
            @PathVariable Long id,
            @RequestBody Restaurant request
    ) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        restaurant.setName(request.getName());
        restaurant.setDescription(request.getDescription());

        Restaurant updated = restaurantRepository.save(restaurant);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/toggle-open")
    public ResponseEntity<Restaurant> toggleOpenStatus(@PathVariable Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        if (!Boolean.TRUE.equals(restaurant.getIsApproved())
                && !Boolean.TRUE.equals(restaurant.getApproved())) {
            throw new RuntimeException("Restaurant is waiting for admin approval");
        }

        restaurant.setIsOpen(!Boolean.TRUE.equals(restaurant.getIsOpen()));

        Restaurant updated = restaurantRepository.save(restaurant);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/open-status")
    public ResponseEntity<Restaurant> updateOpenStatus(
            @PathVariable Long id,
            @RequestParam Boolean isOpen
    ) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        if (!Boolean.TRUE.equals(restaurant.getIsApproved())
                && !Boolean.TRUE.equals(restaurant.getApproved())) {
            throw new RuntimeException("Restaurant is waiting for admin approval");
        }

        restaurant.setIsOpen(isOpen);

        Restaurant updated = restaurantRepository.save(restaurant);
        return ResponseEntity.ok(updated);
    }

    @PutMapping("/admin/{id}/approve")
    public ResponseEntity<Restaurant> approveRestaurant(@PathVariable Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        restaurant.setIsApproved(true);
        restaurant.setApproved(true);

        Restaurant updated = restaurantRepository.save(restaurant);
        return ResponseEntity.ok(updated);
    }

    @PutMapping("/admin/{id}/reject")
    public ResponseEntity<Restaurant> rejectRestaurant(@PathVariable Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        restaurant.setIsApproved(false);
        restaurant.setApproved(false);
        restaurant.setIsOpen(false);

        Restaurant updated = restaurantRepository.save(restaurant);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/owner/my-restaurants")
    public ResponseEntity<List<Restaurant>> getMyRestaurants(@RequestParam Long ownerId) {
        return ResponseEntity.ok(restaurantRepository.findByOwnerId(ownerId));
    }
}