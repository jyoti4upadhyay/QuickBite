package com.quickbite.cart.mapper;

import com.quickbite.cart.dto.response.CartItemResponse;
import com.quickbite.cart.dto.response.CartResponse;
import com.quickbite.cart.entity.Cart;
import com.quickbite.cart.entity.CartItem;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CartMapper {

    @Mapping(target = "itemCount", expression = "java(cart.getItems().size())")
    @Mapping(target = "items", source = "items")
    CartResponse toCartResponse(Cart cart);

    @Mapping(target = "effectivePrice", expression = "java(item.getEffectivePrice())")
    @Mapping(target = "lineTotal", expression = "java(item.getLineTotal())")
    CartItemResponse toCartItemResponse(CartItem item);

    List<CartItemResponse> toCartItemResponseList(List<CartItem> items);
}