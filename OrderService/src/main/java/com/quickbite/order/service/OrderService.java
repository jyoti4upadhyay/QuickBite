package com.quickbite.order.service;

import com.quickbite.order.dto.request.AssignAgentRequest;
import com.quickbite.order.dto.request.PlaceOrderRequest;
import com.quickbite.order.dto.request.UpdateDeliveryStatusRequest;
import com.quickbite.order.dto.request.UpdateOrderStatusRequest;
import com.quickbite.order.dto.response.OrderResponse;
import com.quickbite.order.dto.response.OrderSummaryResponse;
import com.quickbite.order.entity.OrderStatus;

import java.util.List;

public interface OrderService {

    OrderResponse placeOrder(PlaceOrderRequest request);

    OrderResponse reorderFromHistory(Long existingOrderId, Long customerId,
                                     String deliveryAddress, String paymentMode);

    OrderResponse getOrderById(Long orderId);

    List<OrderSummaryResponse> getOrdersByCustomer(Long customerId);

    List<OrderSummaryResponse> getOrdersByRestaurant(Long restaurantId);

    List<OrderSummaryResponse> getActiveOrdersByCustomer(Long customerId);

    List<OrderSummaryResponse> getActiveOrdersByRestaurant(Long restaurantId);

    List<OrderSummaryResponse> getOrdersByDeliveryAgent(Long agentId);

    List<OrderSummaryResponse> getUnassignedOrders();

    List<OrderSummaryResponse> getOrdersByStatus(OrderStatus status);

    List<OrderSummaryResponse> getAllOrders();

    OrderResponse updateOrderStatus(Long orderId, UpdateOrderStatusRequest request);

    OrderResponse updateDeliveryStatus(Long orderId, UpdateDeliveryStatusRequest request);

    OrderResponse assignDeliveryAgent(Long orderId, AssignAgentRequest request);

    OrderResponse cancelOrder(Long orderId, String reason);

    long countOrdersByRestaurant(Long restaurantId);

    long countTotalOrders();

    Double getTotalRevenueByRestaurant(Long restaurantId);
}