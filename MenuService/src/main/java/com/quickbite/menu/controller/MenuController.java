package com.quickbite.menu.controller;

import com.quickbite.menu.dto.request.CreateCategoryRequest;
import com.quickbite.menu.dto.request.CreateMenuItemRequest;
import com.quickbite.menu.dto.request.UpdateCategoryRequest;
import com.quickbite.menu.dto.request.UpdateMenuItemRequest;
import com.quickbite.menu.dto.response.ApiResponse;
import com.quickbite.menu.dto.response.MenuCategoryResponse;
import com.quickbite.menu.dto.response.MenuItemResponse;
import com.quickbite.menu.service.MenuService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/menu")
@RequiredArgsConstructor
@Slf4j
public class MenuController {

    private final MenuService menuService;

    // ═══════════════════════════════════════════════════════════════════
    //  CATEGORY ENDPOINTS
    // ═══════════════════════════════════════════════════════════════════

    /**
     * POST /api/v1/menu/categories
     * Create a new menu category — RESTAURANT_OWNER or ADMIN only
     */
    @PostMapping("/categories")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<MenuCategoryResponse>> createCategory(
            @Valid @RequestBody CreateCategoryRequest request) {
        log.info("POST /categories — restaurant {}", request.getRestaurantId());
        MenuCategoryResponse response = menuService.createCategory(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Category created successfully", response));
    }

    /**
     * GET /api/v1/menu/categories/{categoryId}
     * Get single category by ID — public
     */
    @GetMapping("/categories/{categoryId}")
    public ResponseEntity<ApiResponse<MenuCategoryResponse>> getCategoryById(
            @PathVariable Long categoryId) {
        return ResponseEntity.ok(ApiResponse.success(menuService.getCategoryById(categoryId)));
    }

    /**
     * GET /api/v1/menu/categories/restaurant/{restaurantId}
     * Get all active categories for a restaurant — public
     */
    @GetMapping("/categories/restaurant/{restaurantId}")
    public ResponseEntity<ApiResponse<List<MenuCategoryResponse>>> getCategoriesByRestaurant(
            @PathVariable Long restaurantId) {
        return ResponseEntity.ok(ApiResponse.success(
                menuService.getCategoriesByRestaurant(restaurantId)));
    }

    /**
     * GET /api/v1/menu/restaurant/{restaurantId}
     * Get full menu (categories + items) for a restaurant — public
     */
    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<ApiResponse<List<MenuCategoryResponse>>> getFullMenu(
            @PathVariable Long restaurantId) {
        log.debug("GET full menu for restaurant {}", restaurantId);
        return ResponseEntity.ok(ApiResponse.success(
                "Menu fetched successfully",
                menuService.getFullMenuByRestaurant(restaurantId)));
    }

    /**
     * PUT /api/v1/menu/categories/{categoryId}
     * Update category — RESTAURANT_OWNER or ADMIN only
     */
    @PutMapping("/categories/{categoryId}")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<MenuCategoryResponse>> updateCategory(
            @PathVariable Long categoryId,
            @Valid @RequestBody UpdateCategoryRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                "Category updated successfully",
                menuService.updateCategory(categoryId, request)));
    }

    /**
     * DELETE /api/v1/menu/categories/{categoryId}
     * Soft-delete a category — RESTAURANT_OWNER or ADMIN only
     */
    @DeleteMapping("/categories/{categoryId}")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(@PathVariable Long categoryId) {
        menuService.deleteCategory(categoryId);
        return ResponseEntity.ok(ApiResponse.success("Category deleted successfully", null));
    }

    // ═══════════════════════════════════════════════════════════════════
    //  MENU ITEM ENDPOINTS
    // ═══════════════════════════════════════════════════════════════════

    /**
     * POST /api/v1/menu/items
     * Add a new menu item — RESTAURANT_OWNER or ADMIN only
     */
    @PostMapping("/items")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<MenuItemResponse>> addMenuItem(
            @Valid @RequestBody CreateMenuItemRequest request) {
        log.info("POST /items — restaurant {}, item '{}'", request.getRestaurantId(), request.getName());
        MenuItemResponse response = menuService.addMenuItem(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Menu item added successfully", response));
    }

    /**
     * GET /api/v1/menu/items/{itemId}
     * Get item by ID — public
     */
    @GetMapping("/items/{itemId}")
    public ResponseEntity<ApiResponse<MenuItemResponse>> getMenuItemById(@PathVariable Long itemId) {
        return ResponseEntity.ok(ApiResponse.success(menuService.getMenuItemById(itemId)));
    }

    /**
     * GET /api/v1/menu/items/restaurant/{restaurantId}
     * Get all active items for a restaurant — public
     */
    @GetMapping("/items/restaurant/{restaurantId}")
    public ResponseEntity<ApiResponse<List<MenuItemResponse>>> getItemsByRestaurant(
            @PathVariable Long restaurantId) {
        return ResponseEntity.ok(ApiResponse.success(menuService.getItemsByRestaurant(restaurantId)));
    }

    /**
     * GET /api/v1/menu/items/category/{categoryId}
     * Get all active items in a category — public
     */
    @GetMapping("/items/category/{categoryId}")
    public ResponseEntity<ApiResponse<List<MenuItemResponse>>> getItemsByCategory(
            @PathVariable Long categoryId) {
        return ResponseEntity.ok(ApiResponse.success(menuService.getItemsByCategory(categoryId)));
    }

    /**
     * GET /api/v1/menu/items/restaurant/{restaurantId}/veg
     * Get only veg items — public
     */
    @GetMapping("/items/restaurant/{restaurantId}/veg")
    public ResponseEntity<ApiResponse<List<MenuItemResponse>>> getVegItems(
            @PathVariable Long restaurantId) {
        return ResponseEntity.ok(ApiResponse.success(menuService.getVegItems(restaurantId)));
    }

    /**
     * GET /api/v1/menu/items/restaurant/{restaurantId}/available
     * Get only available items — public
     */
    @GetMapping("/items/restaurant/{restaurantId}/available")
    public ResponseEntity<ApiResponse<List<MenuItemResponse>>> getAvailableItems(
            @PathVariable Long restaurantId) {
        return ResponseEntity.ok(ApiResponse.success(menuService.getAvailableItems(restaurantId)));
    }

    /**
     * GET /api/v1/menu/items/restaurant/{restaurantId}/search?keyword=pizza
     * Search items within a restaurant — public
     */
    @GetMapping("/items/restaurant/{restaurantId}/search")
    public ResponseEntity<ApiResponse<List<MenuItemResponse>>> searchMenuItems(
            @PathVariable Long restaurantId,
            @RequestParam String keyword) {
        return ResponseEntity.ok(ApiResponse.success(
                menuService.searchMenuItems(restaurantId, keyword)));
    }

    /**
     * GET /api/v1/menu/items/search?keyword=biryani
     * Search items across all restaurants — public
     */
    @GetMapping("/items/search")
    public ResponseEntity<ApiResponse<List<MenuItemResponse>>> searchAllMenuItems(
            @RequestParam String keyword) {
        return ResponseEntity.ok(ApiResponse.success(menuService.searchAllMenuItems(keyword)));
    }

    /**
     * PUT /api/v1/menu/items/{itemId}
     * Update item details — RESTAURANT_OWNER or ADMIN only
     */
    @PutMapping("/items/{itemId}")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<MenuItemResponse>> updateMenuItem(
            @PathVariable Long itemId,
            @Valid @RequestBody UpdateMenuItemRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                "Menu item updated successfully",
                menuService.updateMenuItem(itemId, request)));
    }

    /**
     * PATCH /api/v1/menu/items/{itemId}/toggle-availability
     * Toggle in-stock / out-of-stock — RESTAURANT_OWNER or ADMIN only
     */
    @PatchMapping("/items/{itemId}/toggle-availability")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<MenuItemResponse>> toggleAvailability(
            @PathVariable Long itemId) {
        return ResponseEntity.ok(ApiResponse.success(
                "Item availability toggled",
                menuService.toggleAvailability(itemId)));
    }

    /**
     * DELETE /api/v1/menu/items/{itemId}
     * Soft-delete item — RESTAURANT_OWNER or ADMIN only
     */
    @DeleteMapping("/items/{itemId}")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteMenuItem(@PathVariable Long itemId) {
        menuService.deleteMenuItem(itemId);
        return ResponseEntity.ok(ApiResponse.success("Menu item deleted successfully", null));
    }

    /**
     * GET /api/v1/menu/items/restaurant/{restaurantId}/count
     * Count active items — internal/admin use
     */
    @GetMapping("/items/restaurant/{restaurantId}/count")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Integer>> countItems(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(ApiResponse.success(menuService.countItemsByRestaurant(restaurantId)));
    }
}