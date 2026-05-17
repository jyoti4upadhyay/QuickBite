package com.quickbite.order.mapper;

import com.quickbite.order.dto.response.OrderItemResponse;
import com.quickbite.order.dto.response.OrderResponse;
import com.quickbite.order.dto.response.OrderSummaryResponse;
import com.quickbite.order.entity.Order;
import com.quickbite.order.entity.OrderItem;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface OrderMapper {

    // ── Order → OrderResponse ─────────────────────────
    @Mapping(target = "totalItems",
            expression = "java(order.getOrderItems() != null ? order.getOrderItems().size() : 0)")
    OrderResponse toOrderResponse(Order order);

    // ── Order → OrderSummaryResponse ─────────────────
    @Mapping(target = "totalItems",
            expression = "java(order.getOrderItems() != null ? order.getOrderItems().size() : 0)")
    OrderSummaryResponse toOrderSummaryResponse(Order order);

    // ── OrderItem → OrderItemResponse ────────────────
    OrderItemResponse toOrderItemResponse(OrderItem item);

    // ── Lists ───────────────────────────────────────
    List<OrderResponse> toOrderResponseList(List<Order> orders);

    List<OrderSummaryResponse> toOrderSummaryResponseList(List<Order> orders);
}
