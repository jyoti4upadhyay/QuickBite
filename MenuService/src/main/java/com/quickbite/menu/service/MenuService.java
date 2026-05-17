package com.quickbite.menu.service;

import com.quickbite.menu.dto.request.CreateCategoryRequest;
import com.quickbite.menu.dto.request.CreateMenuItemRequest;
import com.quickbite.menu.dto.request.UpdateCategoryRequest;
import com.quickbite.menu.dto.request.UpdateMenuItemRequest;
import com.quickbite.menu.dto.response.MenuCategoryResponse;
import com.quickbite.menu.dto.response.MenuItemResponse;

import java.util.List;

public interface MenuService {

    // ── Category operations ──────────────────────────────────────────────────
    MenuCategoryResponse createCategory(CreateCategoryRequest request);
    MenuCategoryResponse getCategoryById(Long categoryId);
    List<MenuCategoryResponse> getCategoriesByRestaurant(Long restaurantId);
    List<MenuCategoryResponse> getFullMenuByRestaurant(Long restaurantId);
    MenuCategoryResponse updateCategory(Long categoryId, UpdateCategoryRequest request);
    void deleteCategory(Long categoryId);

    // ── MenuItem operations ──────────────────────────────────────────────────
    MenuItemResponse addMenuItem(CreateMenuItemRequest request);
    MenuItemResponse getMenuItemById(Long itemId);
    List<MenuItemResponse> getItemsByRestaurant(Long restaurantId);
    List<MenuItemResponse> getItemsByCategory(Long categoryId);
    List<MenuItemResponse> getVegItems(Long restaurantId);
    List<MenuItemResponse> getAvailableItems(Long restaurantId);
    List<MenuItemResponse> searchMenuItems(Long restaurantId, String keyword);
    List<MenuItemResponse> searchAllMenuItems(String keyword);
    MenuItemResponse updateMenuItem(Long itemId, UpdateMenuItemRequest request);
    MenuItemResponse toggleAvailability(Long itemId);
    void deleteMenuItem(Long itemId);
    void updateItemRating(Long itemId, Double newRating);
    int countItemsByRestaurant(Long restaurantId);
}