package com.quickbite.restaurant.service.impl;

import com.quickbite.restaurant.dto.request.*;
import com.quickbite.restaurant.dto.response.RestaurantResponse;
import com.quickbite.restaurant.entity.OperatingHour;
import com.quickbite.restaurant.entity.Restaurant;
import com.quickbite.restaurant.exception.*;
import com.quickbite.restaurant.mapper.RestaurantMapper;
import com.quickbite.restaurant.repository.OperatingHourRepository;
import com.quickbite.restaurant.repository.RestaurantRepository;
import com.quickbite.restaurant.service.RestaurantService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class RestaurantServiceImpl implements RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final OperatingHourRepository operatingHourRepository;
    private final RestaurantMapper mapper;

    @Value("${app.geo.max-search-radius-km:50.0}")
    private double maxRadiusKm;

    @Override
    public RestaurantResponse register(CreateRestaurantRequest request, Long ownerId) {

        Restaurant restaurant = mapper.toEntity(request);
        restaurant.setOwnerId(ownerId);
        restaurant.setIsApproved(false);
        restaurant.setIsOpen(false);
        restaurant.setIsActive(true);
        restaurant.setAvgRating(0.0);
        restaurant.setTotalRatings(0);
        restaurant.setRevenue(BigDecimal.ZERO);

        Restaurant saved = restaurantRepository.save(restaurant);

        if (!CollectionUtils.isEmpty(request.getOperatingHours())) {
            saveOperatingHours(saved, request.getOperatingHours());
        }

        return mapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "restaurants", key = "#id")
    public RestaurantResponse getById(Long id) {
        return mapper.toResponse(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public RestaurantResponse getByIdForOwner(Long id, Long ownerId) {
        Restaurant restaurant = restaurantRepository.findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        return mapper.toResponse(restaurant);
    }

    @Override
    @CacheEvict(value = "restaurants", allEntries = true)
    public RestaurantResponse update(Long id, UpdateRestaurantRequest request, Long ownerId) {

        Restaurant restaurant = restaurantRepository.findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        mapper.updateRestaurantFromRequest(request, restaurant);

        return mapper.toResponse(restaurantRepository.save(restaurant));
    }

    @Override
    @CacheEvict(value = "restaurants", allEntries = true)
    public void delete(Long id, Long ownerId) {

        Restaurant restaurant = restaurantRepository.findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        restaurant.setIsActive(false);
        restaurantRepository.save(restaurant);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RestaurantResponse> getByCity(String city, Pageable pageable) {
        return restaurantRepository.findAll(pageable)
                .map(mapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RestaurantResponse> getByCuisine(String cuisine, Pageable pageable) {
        return restaurantRepository.findAll(pageable)
                .map(mapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RestaurantResponse> search(String query, Pageable pageable) {
        return restaurantRepository.findAll(pageable)
                .map(mapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RestaurantResponse> getNearby(double lat, double lng, double radiusKm) {

        validateCoordinates(lat, lng);
        double radius = Math.min(radiusKm, maxRadiusKm);

        List<RestaurantResponse> result = new ArrayList<>();

        for (Restaurant r : restaurantRepository.findAll()) {
            double distance = haversineKm(lat, lng, r.getLatitude(), r.getLongitude());

            if (distance <= radius) {
                RestaurantResponse resp = mapper.toResponse(r);
                resp.setDistanceKm(distance);
                result.add(resp);
            }
        }

        return result;
    }

    @Override
    public List<RestaurantResponse> getByOwner(Long ownerId) {
        return mapper.toResponseList(restaurantRepository.findByOwnerId(ownerId));
    }

    @Override
    public RestaurantResponse toggleOpen(Long id, Long ownerId) {

        Restaurant restaurant = restaurantRepository.findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        if (!restaurant.getIsApproved()) {
            throw new RestaurantNotApprovedException("Restaurant not approved");
        }

        restaurant.setIsOpen(!restaurant.getIsOpen());

        return mapper.toResponse(restaurantRepository.save(restaurant));
    }

    @Override
    public void updateOperatingHours(Long id, Long ownerId, List<OperatingHourRequest> hours) {

        Restaurant restaurant = restaurantRepository.findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        operatingHourRepository.deleteByRestaurantId(id);
        saveOperatingHours(restaurant, hours);
    }

    @Override
    public RestaurantResponse approve(Long id, ApprovalRequest request, Long adminId) {

        Restaurant restaurant = findOrThrow(id);

        restaurant.setIsApproved(request.getApproved());
        restaurant.setApprovedBy(adminId);
        restaurant.setApprovedAt(LocalDateTime.now());

        return mapper.toResponse(restaurantRepository.save(restaurant));
    }

    @Override
    public List<RestaurantResponse> getPendingApproval() {
        List<RestaurantResponse> list = new ArrayList<>();

        for (Restaurant r : restaurantRepository.findAll()) {
            if (!r.getIsApproved()) {
                list.add(mapper.toResponse(r));
            }
        }

        return list;
    }

    @Override
    public Page<RestaurantResponse> getAll(Pageable pageable) {
        return restaurantRepository.findAll(pageable)
                .map(mapper::toResponse);
    }

    @Override
    public void updateRating(Long restaurantId, double newRating) {

        Restaurant restaurant = findOrThrow(restaurantId);
        restaurant.setAvgRating(newRating);

        restaurantRepository.save(restaurant);
    }

    @Override
    public void addRevenue(Long restaurantId, BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Revenue amount must be greater than zero");
        }

        Restaurant restaurant = findOrThrow(restaurantId);

        BigDecimal currentRevenue = restaurant.getRevenue() == null
                ? BigDecimal.ZERO
                : restaurant.getRevenue();

        restaurant.setRevenue(currentRevenue.add(amount));

        restaurantRepository.save(restaurant);

        log.info("Revenue {} added to restaurant {}", amount, restaurantId);
    }

    @Override
    public List<Object[]> getRestaurantCountByCity() {

        return restaurantRepository.findAll()
                .stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        Restaurant::getCity,
                        java.util.stream.Collectors.counting()
                ))
                .entrySet()
                .stream()
                .map(e -> new Object[]{e.getKey(), e.getValue()})
                .toList();
    }

    private Restaurant findOrThrow(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
    }

    private void saveOperatingHours(Restaurant restaurant, List<OperatingHourRequest> requests) {

        List<OperatingHour> list = new ArrayList<>();

        for (OperatingHourRequest req : requests) {
            list.add(OperatingHour.builder()
                    .restaurant(restaurant)
                    .dayOfWeek(req.getDayOfWeek())
                    .openTime(req.getOpenTime())
                    .closeTime(req.getCloseTime())
                    .isClosed(req.getIsClosed())
                    .build());
        }

        operatingHourRepository.saveAll(list);
    }

    private void validateCoordinates(double lat, double lng) {
        if (lat < -90 || lat > 90 || lng < -180 || lng > 180) {
            throw new InvalidGeoCoordinatesException("Invalid coordinates");
        }
    }

    public static double haversineKm(double lat1, double lon1,
                                     double lat2, double lon2) {

        final double R = 6371.0;

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        return Math.round((R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))) * 10.0) / 10.0;
    }
}