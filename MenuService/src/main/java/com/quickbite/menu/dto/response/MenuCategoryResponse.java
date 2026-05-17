package com.quickbite.menu.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MenuCategoryResponse {

    private Long categoryId;
    private Long restaurantId;
    private String name;
    private String description;
    private String imageUrl;
    private Integer displayOrder;
    private Boolean isActive;
    private List<MenuItemResponse> items;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}