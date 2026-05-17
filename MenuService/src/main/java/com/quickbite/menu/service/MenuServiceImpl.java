package com.quickbite.menu.service;

import com.quickbite.menu.dto.request.*;
import com.quickbite.menu.dto.response.*;
import com.quickbite.menu.entity.MenuCategory;
import com.quickbite.menu.entity.MenuItem;
import com.quickbite.menu.exception.DuplicateResourceException;
import com.quickbite.menu.exception.ResourceNotFoundException;
import com.quickbite.menu.mapper.MenuMapper;
import com.quickbite.menu.repository.MenuCategoryRepository;
import com.quickbite.menu.repository.MenuItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class MenuServiceImpl implements MenuService {

    private final MenuCategoryRepository categoryRepository;
    private final MenuItemRepository itemRepository;
    private final MenuMapper menuMapper;

    @Override
    @CacheEvict(value = {"menu", "categories"}, key = "#request.restaurantId", allEntries = true)
    public MenuCategoryResponse createCategory(CreateCategoryRequest request) {
        if (categoryRepository.existsByNameAndRestaurantId(request.getName(), request.getRestaurantId())) {
            throw new DuplicateResourceException("Category already exists for this restaurant");
        }

        MenuCategory category = menuMapper.toCategory(request);
        MenuCategory saved = categoryRepository.save(category);

        return menuMapper.toCategoryResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public MenuCategoryResponse getCategoryById(Long categoryId) {
        return menuMapper.toCategoryResponse(findCategoryById(categoryId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MenuCategoryResponse> getCategoriesByRestaurant(Long restaurantId) {
        return menuMapper.toCategoryResponseList(
                categoryRepository.findByRestaurantIdAndIsActiveTrueOrderByDisplayOrderAsc(restaurantId)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<MenuCategoryResponse> getFullMenuByRestaurant(Long restaurantId) {
        return menuMapper.toCategoryResponseList(
                categoryRepository.findFullMenuByRestaurantId(restaurantId)
        );
    }

    @Override
    public MenuCategoryResponse updateCategory(Long categoryId, UpdateCategoryRequest request) {
        MenuCategory category = findCategoryById(categoryId);

        if (request.getName() != null) category.setName(request.getName());
        if (request.getDescription() != null) category.setDescription(request.getDescription());
        if (request.getImageUrl() != null) category.setImageUrl(request.getImageUrl());
        if (request.getDisplayOrder() != null) category.setDisplayOrder(request.getDisplayOrder());
        if (request.getIsActive() != null) category.setIsActive(request.getIsActive());

        return menuMapper.toCategoryResponse(categoryRepository.save(category));
    }

    @Override
    public void deleteCategory(Long categoryId) {
        MenuCategory category = findCategoryById(categoryId);
        category.setIsActive(false);

        if (category.getItems() != null) {
            category.getItems().forEach(item -> item.setIsActive(false));
        }

        categoryRepository.save(category);
    }

    @Override
    public MenuItemResponse addMenuItem(CreateMenuItemRequest request) {
        MenuCategory category = findCategoryById(request.getCategoryId());

        if (!category.getRestaurantId().equals(request.getRestaurantId())) {
            throw new IllegalArgumentException("Category does not belong to this restaurant");
        }

        MenuItem item = menuMapper.toMenuItem(request);
        item.setCategory(category);
        item.setRestaurantId(request.getRestaurantId());

        MenuItem saved = itemRepository.save(item);

        return menuMapper.toMenuItemResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public MenuItemResponse getMenuItemById(Long itemId) {
        return menuMapper.toMenuItemResponse(findActiveItemById(itemId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MenuItemResponse> getItemsByRestaurant(Long restaurantId) {
        return menuMapper.toMenuItemResponseList(
                itemRepository.findByRestaurantIdAndIsActiveTrueOrderByNameAsc(restaurantId)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<MenuItemResponse> getItemsByCategory(Long categoryId) {
        return menuMapper.toMenuItemResponseList(
                itemRepository.findByCategoryCategoryIdAndIsActiveTrueOrderByNameAsc(categoryId)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<MenuItemResponse> getVegItems(Long restaurantId) {
        return menuMapper.toMenuItemResponseList(
                itemRepository.findByRestaurantIdAndIsVegTrueAndIsActiveTrueOrderByNameAsc(restaurantId)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<MenuItemResponse> getAvailableItems(Long restaurantId) {
        return menuMapper.toMenuItemResponseList(
                itemRepository.findByRestaurantIdAndIsAvailableTrueAndIsActiveTrueOrderByNameAsc(restaurantId)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<MenuItemResponse> searchMenuItems(Long restaurantId, String keyword) {
        return menuMapper.toMenuItemResponseList(
                itemRepository.searchByKeyword(restaurantId, keyword)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<MenuItemResponse> searchAllMenuItems(String keyword) {
        return menuMapper.toMenuItemResponseList(
                itemRepository.searchAllByKeyword(keyword)
        );
    }

    @Override
    public MenuItemResponse updateMenuItem(Long itemId, UpdateMenuItemRequest request) {
        MenuItem item = findActiveItemById(itemId);

        if (request.getName() != null) item.setName(request.getName());
        if (request.getDescription() != null) item.setDescription(request.getDescription());
        if (request.getPrice() != null) item.setPrice(request.getPrice());
        if (request.getDiscountedPrice() != null) item.setDiscountedPrice(request.getDiscountedPrice());
        if (request.getImageUrl() != null) item.setImageUrl(request.getImageUrl());
        if (request.getIsVeg() != null) item.setIsVeg(request.getIsVeg());
        if (request.getIsAvailable() != null) item.setIsAvailable(request.getIsAvailable());
        if (request.getCalories() != null) item.setCalories(request.getCalories());
        if (request.getTags() != null) item.setTags(request.getTags());

        if (request.getCategoryId() != null) {
            MenuCategory category = findCategoryById(request.getCategoryId());
            item.setCategory(category);
        }

        return menuMapper.toMenuItemResponse(itemRepository.save(item));
    }

    @Override
    public MenuItemResponse toggleAvailability(Long itemId) {
        MenuItem item = findActiveItemById(itemId);
        item.setIsAvailable(!Boolean.TRUE.equals(item.getIsAvailable()));
        return menuMapper.toMenuItemResponse(itemRepository.save(item));
    }

    @Override
    public void deleteMenuItem(Long itemId) {
        MenuItem item = findActiveItemById(itemId);
        item.setIsActive(false);
        itemRepository.save(item);
    }

    @Override
    public void updateItemRating(Long itemId, Double newRating) {
        MenuItem item = findActiveItemById(itemId);
        item.setRating(newRating);
        itemRepository.save(item);
    }

    @Override
    @Transactional(readOnly = true)
    public int countItemsByRestaurant(Long restaurantId) {
        return itemRepository.countByRestaurantIdAndIsActiveTrue(restaurantId);
    }

    private MenuCategory findCategoryById(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .filter(category -> Boolean.TRUE.equals(category.getIsActive()))
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
    }

    private MenuItem findActiveItemById(Long itemId) {
        return itemRepository.findById(itemId)
                .filter(item -> Boolean.TRUE.equals(item.getIsActive()))
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found"));
    }
}