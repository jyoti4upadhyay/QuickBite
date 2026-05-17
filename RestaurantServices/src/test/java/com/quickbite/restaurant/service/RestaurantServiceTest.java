package com.quickbite.restaurant.service;

import com.quickbite.restaurant.entity.Restaurant;
import com.quickbite.restaurant.repository.RestaurantRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RestaurantServiceTest {

    @Mock
    private RestaurantRepository restaurantRepository;

    @Test
    void saveRestaurantTest() {

        Restaurant restaurant = new Restaurant();

        when(restaurantRepository.save(any(Restaurant.class)))
                .thenReturn(restaurant);

        Restaurant saved =
                restaurantRepository.save(restaurant);

        assertNotNull(saved);

        verify(restaurantRepository, times(1))
                .save(any(Restaurant.class));
    }

    @Test
    void findRestaurantByIdTest() {

        Restaurant restaurant = new Restaurant();

        when(restaurantRepository.findById(1L))
                .thenReturn(Optional.of(restaurant));

        Optional<Restaurant> result =
                restaurantRepository.findById(1L);

        assertTrue(result.isPresent());

        verify(restaurantRepository, times(1))
                .findById(1L);
    }

    @Test
    void deleteRestaurantTest() {

        doNothing().when(restaurantRepository)
                .deleteById(1L);

        restaurantRepository.deleteById(1L);

        verify(restaurantRepository, times(1))
                .deleteById(1L);
    }
}