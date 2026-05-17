package com.quickbite.menu.service;

import com.quickbite.menu.dto.request.CreateCategoryRequest;
import com.quickbite.menu.dto.request.CreateMenuItemRequest;
import com.quickbite.menu.dto.request.UpdateCategoryRequest;
import com.quickbite.menu.dto.request.UpdateMenuItemRequest;
import com.quickbite.menu.dto.response.MenuCategoryResponse;
import com.quickbite.menu.dto.response.MenuItemResponse;
import com.quickbite.menu.entity.MenuCategory;
import com.quickbite.menu.entity.MenuItem;
import com.quickbite.menu.exception.DuplicateResourceException;
import com.quickbite.menu.exception.ResourceNotFoundException;
import com.quickbite.menu.mapper.MenuMapper;
import com.quickbite.menu.repository.MenuCategoryRepository;
import com.quickbite.menu.repository.MenuItemRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MenuServiceTest {

    @Mock
    private MenuCategoryRepository categoryRepository;

    @Mock
    private MenuItemRepository itemRepository;

    @Mock
    private MenuMapper menuMapper;

    @InjectMocks
    private MenuServiceImpl menuService;

    @Test
    void createCategory_ShouldCreateCategory_WhenNameDoesNotExist() {
        CreateCategoryRequest request = CreateCategoryRequest.builder()
                .restaurantId(101L)
                .name("Burger")
                .description("Burger category")
                .imageUrl("burger.png")
                .displayOrder(1)
                .build();

        MenuCategory category = MenuCategory.builder()
                .restaurantId(101L)
                .name("Burger")
                .description("Burger category")
                .imageUrl("burger.png")
                .displayOrder(1)
                .isActive(true)
                .build();

        MenuCategory savedCategory = MenuCategory.builder()
                .categoryId(1L)
                .restaurantId(101L)
                .name("Burger")
                .description("Burger category")
                .imageUrl("burger.png")
                .displayOrder(1)
                .isActive(true)
                .build();

        MenuCategoryResponse response = MenuCategoryResponse.builder()
                .categoryId(1L)
                .restaurantId(101L)
                .name("Burger")
                .description("Burger category")
                .imageUrl("burger.png")
                .displayOrder(1)
                .isActive(true)
                .build();

        when(categoryRepository.existsByNameAndRestaurantId("Burger", 101L))
                .thenReturn(false);

        when(menuMapper.toCategory(request))
                .thenReturn(category);

        when(categoryRepository.save(category))
                .thenReturn(savedCategory);

        when(menuMapper.toCategoryResponse(savedCategory))
                .thenReturn(response);

        MenuCategoryResponse result = menuService.createCategory(request);

        assertNotNull(result);
        assertEquals(1L, result.getCategoryId());
        assertEquals("Burger", result.getName());

        verify(categoryRepository, times(1)).save(category);
    }

    @Test
    void createCategory_ShouldThrowException_WhenCategoryAlreadyExists() {
        CreateCategoryRequest request = CreateCategoryRequest.builder()
                .restaurantId(101L)
                .name("Burger")
                .build();

        when(categoryRepository.existsByNameAndRestaurantId("Burger", 101L))
                .thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> menuService.createCategory(request));

        verify(categoryRepository, never()).save(any(MenuCategory.class));
    }

    @Test
    void getCategoryById_ShouldReturnCategory_WhenActiveCategoryExists() {
        MenuCategory category = createCategory();

        MenuCategoryResponse response = createCategoryResponse();

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(menuMapper.toCategoryResponse(category))
                .thenReturn(response);

        MenuCategoryResponse result = menuService.getCategoryById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getCategoryId());
        assertEquals("Burger", result.getName());
    }

    @Test
    void getCategoryById_ShouldThrowException_WhenCategoryNotFound() {
        when(categoryRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> menuService.getCategoryById(1L));
    }

    @Test
    void updateCategory_ShouldUpdateCategorySuccessfully() {
        MenuCategory category = createCategory();

        UpdateCategoryRequest request = UpdateCategoryRequest.builder()
                .name("Pizza")
                .description("Pizza category")
                .imageUrl("pizza.png")
                .displayOrder(2)
                .isActive(true)
                .build();

        MenuCategory updatedCategory = createCategory();
        updatedCategory.setName("Pizza");
        updatedCategory.setDescription("Pizza category");
        updatedCategory.setImageUrl("pizza.png");
        updatedCategory.setDisplayOrder(2);

        MenuCategoryResponse response = createCategoryResponse();
        response.setName("Pizza");
        response.setDescription("Pizza category");
        response.setImageUrl("pizza.png");
        response.setDisplayOrder(2);

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(categoryRepository.save(category))
                .thenReturn(updatedCategory);

        when(menuMapper.toCategoryResponse(updatedCategory))
                .thenReturn(response);

        MenuCategoryResponse result = menuService.updateCategory(1L, request);

        assertNotNull(result);
        assertEquals("Pizza", result.getName());
        assertEquals(2, result.getDisplayOrder());

        verify(categoryRepository, times(1)).save(category);
    }

    @Test
    void deleteCategory_ShouldSoftDeleteCategoryAndItems() {
        MenuCategory category = createCategory();

        MenuItem item = createItem();
        category.setItems(new ArrayList<>(List.of(item)));

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(categoryRepository.save(category))
                .thenReturn(category);

        menuService.deleteCategory(1L);

        assertFalse(category.getIsActive());
        assertFalse(item.getIsActive());

        verify(categoryRepository, times(1)).save(category);
    }

    @Test
    void addMenuItem_ShouldAddItem_WhenCategoryBelongsToRestaurant() {
        MenuCategory category = createCategory();

        CreateMenuItemRequest request = CreateMenuItemRequest.builder()
                .restaurantId(101L)
                .categoryId(1L)
                .name("Cheese Burger")
                .description("Tasty burger")
                .price(BigDecimal.valueOf(150))
                .discountedPrice(BigDecimal.valueOf(120))
                .imageUrl("burger.png")
                .isVeg(true)
                .isAvailable(true)
                .calories(250)
                .tags("fast-food")
                .build();

        MenuItem item = createItem();

        MenuItemResponse response = createItemResponse();

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(menuMapper.toMenuItem(request))
                .thenReturn(item);

        when(itemRepository.save(item))
                .thenReturn(item);

        when(menuMapper.toMenuItemResponse(item))
                .thenReturn(response);

        MenuItemResponse result = menuService.addMenuItem(request);

        assertNotNull(result);
        assertEquals(10L, result.getItemId());
        assertEquals("Cheese Burger", result.getName());
        assertEquals(category, item.getCategory());
        assertEquals(101L, item.getRestaurantId());

        verify(itemRepository, times(1)).save(item);
    }

    @Test
    void addMenuItem_ShouldThrowException_WhenCategoryDoesNotBelongToRestaurant() {
        MenuCategory category = createCategory();
        category.setRestaurantId(999L);

        CreateMenuItemRequest request = CreateMenuItemRequest.builder()
                .restaurantId(101L)
                .categoryId(1L)
                .name("Cheese Burger")
                .price(BigDecimal.valueOf(150))
                .build();

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        assertThrows(IllegalArgumentException.class,
                () -> menuService.addMenuItem(request));

        verify(itemRepository, never()).save(any(MenuItem.class));
    }

    @Test
    void getMenuItemById_ShouldReturnItem_WhenActiveItemExists() {
        MenuItem item = createItem();

        MenuItemResponse response = createItemResponse();

        when(itemRepository.findById(10L))
                .thenReturn(Optional.of(item));

        when(menuMapper.toMenuItemResponse(item))
                .thenReturn(response);

        MenuItemResponse result = menuService.getMenuItemById(10L);

        assertNotNull(result);
        assertEquals(10L, result.getItemId());
        assertEquals("Cheese Burger", result.getName());
    }

    @Test
    void getMenuItemById_ShouldThrowException_WhenItemNotFound() {
        when(itemRepository.findById(10L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> menuService.getMenuItemById(10L));
    }

    @Test
    void updateMenuItem_ShouldUpdateItemSuccessfully() {
        MenuItem item = createItem();

        UpdateMenuItemRequest request = UpdateMenuItemRequest.builder()
                .name("Double Cheese Burger")
                .description("Updated burger")
                .price(BigDecimal.valueOf(200))
                .discountedPrice(BigDecimal.valueOf(170))
                .imageUrl("new-burger.png")
                .isVeg(false)
                .isAvailable(false)
                .calories(400)
                .tags("non-veg")
                .build();

        MenuItem updatedItem = createItem();
        updatedItem.setName("Double Cheese Burger");
        updatedItem.setPrice(BigDecimal.valueOf(200));
        updatedItem.setDiscountedPrice(BigDecimal.valueOf(170));
        updatedItem.setIsVeg(false);
        updatedItem.setIsAvailable(false);

        MenuItemResponse response = createItemResponse();
        response.setName("Double Cheese Burger");
        response.setPrice(BigDecimal.valueOf(200));
        response.setDiscountedPrice(BigDecimal.valueOf(170));
        response.setIsVeg(false);
        response.setIsAvailable(false);

        when(itemRepository.findById(10L))
                .thenReturn(Optional.of(item));

        when(itemRepository.save(item))
                .thenReturn(updatedItem);

        when(menuMapper.toMenuItemResponse(updatedItem))
                .thenReturn(response);

        MenuItemResponse result = menuService.updateMenuItem(10L, request);

        assertNotNull(result);
        assertEquals("Double Cheese Burger", result.getName());
        assertFalse(result.getIsAvailable());

        verify(itemRepository, times(1)).save(item);
    }

    @Test
    void toggleAvailability_ShouldToggleItemAvailability() {
        MenuItem item = createItem();
        item.setIsAvailable(true);

        MenuItem savedItem = createItem();
        savedItem.setIsAvailable(false);

        MenuItemResponse response = createItemResponse();
        response.setIsAvailable(false);

        when(itemRepository.findById(10L))
                .thenReturn(Optional.of(item));

        when(itemRepository.save(item))
                .thenReturn(savedItem);

        when(menuMapper.toMenuItemResponse(savedItem))
                .thenReturn(response);

        MenuItemResponse result = menuService.toggleAvailability(10L);

        assertNotNull(result);
        assertFalse(result.getIsAvailable());
        assertFalse(item.getIsAvailable());

        verify(itemRepository, times(1)).save(item);
    }

    @Test
    void deleteMenuItem_ShouldSoftDeleteMenuItem() {
        MenuItem item = createItem();

        when(itemRepository.findById(10L))
                .thenReturn(Optional.of(item));

        when(itemRepository.save(item))
                .thenReturn(item);

        menuService.deleteMenuItem(10L);

        assertFalse(item.getIsActive());

        verify(itemRepository, times(1)).save(item);
    }

    @Test
    void updateItemRating_ShouldUpdateRatingSuccessfully() {
        MenuItem item = createItem();

        when(itemRepository.findById(10L))
                .thenReturn(Optional.of(item));

        when(itemRepository.save(item))
                .thenReturn(item);

        menuService.updateItemRating(10L, 4.5);

        assertEquals(4.5, item.getRating());

        verify(itemRepository, times(1)).save(item);
    }

    @Test
    void getItemsByRestaurant_ShouldReturnItems() {
        MenuItem item = createItem();

        MenuItemResponse response = createItemResponse();

        when(itemRepository.findByRestaurantIdAndIsActiveTrueOrderByNameAsc(101L))
                .thenReturn(List.of(item));

        when(menuMapper.toMenuItemResponseList(List.of(item)))
                .thenReturn(List.of(response));

        List<MenuItemResponse> result = menuService.getItemsByRestaurant(101L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Cheese Burger", result.get(0).getName());
    }

    @Test
    void searchAllMenuItems_ShouldReturnMatchingItems() {
        MenuItem item = createItem();

        MenuItemResponse response = createItemResponse();

        when(itemRepository.searchAllByKeyword("burger"))
                .thenReturn(List.of(item));

        when(menuMapper.toMenuItemResponseList(List.of(item)))
                .thenReturn(List.of(response));

        List<MenuItemResponse> result = menuService.searchAllMenuItems("burger");

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void countItemsByRestaurant_ShouldReturnCount() {
        when(itemRepository.countByRestaurantIdAndIsActiveTrue(101L))
                .thenReturn(5);

        int result = menuService.countItemsByRestaurant(101L);

        assertEquals(5, result);
    }

    private MenuCategory createCategory() {
        return MenuCategory.builder()
                .categoryId(1L)
                .restaurantId(101L)
                .name("Burger")
                .description("Burger category")
                .imageUrl("burger.png")
                .displayOrder(1)
                .isActive(true)
                .items(new ArrayList<>())
                .build();
    }

    private MenuCategoryResponse createCategoryResponse() {
        return MenuCategoryResponse.builder()
                .categoryId(1L)
                .restaurantId(101L)
                .name("Burger")
                .description("Burger category")
                .imageUrl("burger.png")
                .displayOrder(1)
                .isActive(true)
                .build();
    }

    private MenuItem createItem() {
        MenuCategory category = createCategory();

        return MenuItem.builder()
                .itemId(10L)
                .restaurantId(101L)
                .category(category)
                .name("Cheese Burger")
                .description("Tasty burger")
                .price(BigDecimal.valueOf(150))
                .discountedPrice(BigDecimal.valueOf(120))
                .imageUrl("burger.png")
                .isVeg(true)
                .isAvailable(true)
                .isActive(true)
                .rating(0.0)
                .calories(250)
                .tags("fast-food")
                .build();
    }

    private MenuItemResponse createItemResponse() {
        return MenuItemResponse.builder()
                .itemId(10L)
                .restaurantId(101L)
                .categoryId(1L)
                .categoryName("Burger")
                .name("Cheese Burger")
                .description("Tasty burger")
                .price(BigDecimal.valueOf(150))
                .discountedPrice(BigDecimal.valueOf(120))
                .effectivePrice(BigDecimal.valueOf(120))
                .imageUrl("burger.png")
                .isVeg(true)
                .isAvailable(true)
                .isActive(true)
                .rating(0.0)
                .calories(250)
                .tags("fast-food")
                .build();
    }
}