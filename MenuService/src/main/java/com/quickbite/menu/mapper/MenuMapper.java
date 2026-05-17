package com.quickbite.menu.mapper;

import com.quickbite.menu.dto.request.CreateCategoryRequest;
import com.quickbite.menu.dto.request.CreateMenuItemRequest;
import com.quickbite.menu.dto.response.MenuCategoryResponse;
import com.quickbite.menu.dto.response.MenuItemResponse;
import com.quickbite.menu.entity.MenuCategory;
import com.quickbite.menu.entity.MenuItem;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface MenuMapper {

    @Mapping(target = "categoryId", ignore = true)
    @Mapping(target = "isActive", constant = "true")
    @Mapping(target = "items", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    MenuCategory toCategory(CreateCategoryRequest request);

    @Mapping(target = "items", source = "items")
    MenuCategoryResponse toCategoryResponse(MenuCategory category);

    List<MenuCategoryResponse> toCategoryResponseList(List<MenuCategory> categories);

    @Mapping(target = "itemId", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "isActive", constant = "true")
    @Mapping(target = "rating", constant = "0.0")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    MenuItem toMenuItem(CreateMenuItemRequest request);

    @Mapping(target = "categoryId", source = "category.categoryId")
    @Mapping(target = "categoryName", source = "category.name")
    @Mapping(target = "effectivePrice", expression = "java(item.getEffectivePrice())")
    MenuItemResponse toMenuItemResponse(MenuItem item);

    List<MenuItemResponse> toMenuItemResponseList(List<MenuItem> items);
}