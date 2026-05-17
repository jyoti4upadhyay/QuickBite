package com.quickbite.restaurant.mapper;

import com.quickbite.restaurant.dto.request.CreateRestaurantRequest;
import com.quickbite.restaurant.dto.request.OperatingHourRequest;
import com.quickbite.restaurant.dto.response.RestaurantResponse;
import com.quickbite.restaurant.entity.OperatingHour;
import com.quickbite.restaurant.entity.Restaurant;
import org.mapstruct.*;

import java.util.List;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface RestaurantMapper {

    @Mapping(target = "id",          ignore = true)
    @Mapping(target = "ownerId",     ignore = true)   // set in service
    @Mapping(target = "isApproved",  ignore = true)
    @Mapping(target = "approvalNote",ignore = true)
    @Mapping(target = "approvedAt",  ignore = true)
    @Mapping(target = "approvedBy",  ignore = true)
    @Mapping(target = "isOpen",      ignore = true)
    @Mapping(target = "isActive",    ignore = true)
    @Mapping(target = "avgRating",   ignore = true)
    @Mapping(target = "totalRatings",ignore = true)
    @Mapping(target = "operatingHours", ignore = true)
    @Mapping(target = "createdAt",   ignore = true)
    @Mapping(target = "updatedAt",   ignore = true)
    Restaurant toEntity(CreateRestaurantRequest request);

    RestaurantResponse toResponse(Restaurant restaurant);

    List<RestaurantResponse> toResponseList(List<Restaurant> restaurants);

    RestaurantResponse.OperatingHourResponse toHourResponse(OperatingHour hour);

    @Mapping(target = "id",         ignore = true)
    @Mapping(target = "restaurant", ignore = true)
    OperatingHour toHourEntity(OperatingHourRequest request);

    /**
     * Partial update – only non-null fields from the request are copied.
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id",           ignore = true)
    @Mapping(target = "ownerId",      ignore = true)
    @Mapping(target = "isApproved",   ignore = true)
    @Mapping(target = "approvalNote", ignore = true)
    @Mapping(target = "approvedAt",   ignore = true)
    @Mapping(target = "approvedBy",   ignore = true)
    @Mapping(target = "isOpen",       ignore = true)
    @Mapping(target = "isActive",     ignore = true)
    @Mapping(target = "avgRating",    ignore = true)
    @Mapping(target = "totalRatings", ignore = true)
    @Mapping(target = "operatingHours", ignore = true)
    @Mapping(target = "createdAt",    ignore = true)
    @Mapping(target = "updatedAt",    ignore = true)
    void updateRestaurantFromRequest(
            com.quickbite.restaurant.dto.request.UpdateRestaurantRequest request,
            @MappingTarget Restaurant restaurant);
}