package com.quickbite.order.service;

import com.quickbite.order.client.CartServiceClient;
import com.quickbite.order.client.RestaurantServiceClient;
import com.quickbite.order.client.dto.ApiClientResponse;
import com.quickbite.order.client.dto.CartClientResponse;
import com.quickbite.order.client.dto.CartItemClientResponse;
import com.quickbite.order.dto.request.PlaceOrderRequest;
import com.quickbite.order.dto.request.UpdateOrderStatusRequest;
import com.quickbite.order.dto.response.OrderResponse;
import com.quickbite.order.entity.Order;
import com.quickbite.order.entity.OrderStatus;
import com.quickbite.order.entity.PaymentMode;
import com.quickbite.order.event.OrderEventPublisher;
import com.quickbite.order.mapper.OrderMapper;
import com.quickbite.order.repository.OrderRepository;
import com.quickbite.order.service.impl.OrderServiceImpl;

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
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CartServiceClient cartServiceClient;

    @Mock
    private RestaurantServiceClient restaurantServiceClient;

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private OrderEventPublisher eventPublisher;

    @InjectMocks
    private OrderServiceImpl orderService;

    @Test
    void placeOrder_ShouldPlaceOrderSuccessfully() {

        PlaceOrderRequest request = PlaceOrderRequest.builder()
                .customerId(1L)
                .paymentMode(PaymentMode.COD)
                .deliveryAddress("Mathura")
                .specialInstructions("No onion")
                .promoCode("WELCOME10")
                .build();

        CartItemClientResponse cartItem = CartItemClientResponse.builder()
                .menuItemId(501L)
                .itemName("Burger")
                .basePrice(BigDecimal.valueOf(100))
                .effectivePrice(BigDecimal.valueOf(80))
                .quantity(2)
                .customization("Extra cheese")
                .imageUrl("burger.png")
                .isVeg(true)
                .build();

        CartClientResponse cart = CartClientResponse.builder()
                .cartId(10L)
                .customerId(1L)
                .restaurantId(101L)
                .subTotal(BigDecimal.valueOf(200))
                .discountAmount(BigDecimal.valueOf(40))
                .totalPrice(BigDecimal.valueOf(160))
                .items(List.of(cartItem))
                .build();

        Order savedOrder = Order.builder()
                .orderId(1L)
                .customerId(1L)
                .restaurantId(101L)
                .subTotal(BigDecimal.valueOf(200))
                .discountAmount(BigDecimal.valueOf(40))
                .finalAmount(BigDecimal.valueOf(160))
                .paymentMode(PaymentMode.COD)
                .orderStatus(OrderStatus.PLACED)
                .deliveryAddress("Mathura")
                .specialInstructions("No onion")
                .promoCode("WELCOME10")
                .orderItems(new ArrayList<>())
                .build();

        OrderResponse response = OrderResponse.builder()
                .orderId(1L)
                .customerId(1L)
                .restaurantId(101L)
                .finalAmount(BigDecimal.valueOf(160))
                .paymentMode(PaymentMode.COD)
                .orderStatus(OrderStatus.PLACED)
                .deliveryAddress("Mathura")
                .build();

        when(cartServiceClient.getCart(1L))
                .thenReturn(new ApiClientResponse<>(true, "success", cart, 200));

        when(orderRepository.save(any(Order.class)))
                .thenReturn(savedOrder);

        doNothing().when(cartServiceClient).clearCart(1L);

        when(restaurantServiceClient.getRestaurantById(anyLong()))
                .thenReturn(null);

        when(orderMapper.toOrderResponse(savedOrder))
                .thenReturn(response);

        OrderResponse result = orderService.placeOrder(request);

        assertNotNull(result);
        assertEquals(1L, result.getOrderId());
        assertEquals(OrderStatus.PLACED, result.getOrderStatus());

        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void getOrderById_ShouldReturnOrder_WhenOrderExists() {

        Order order = Order.builder()
                .orderId(1L)
                .customerId(1L)
                .restaurantId(101L)
                .finalAmount(BigDecimal.valueOf(160))
                .paymentMode(PaymentMode.COD)
                .orderStatus(OrderStatus.PLACED)
                .deliveryAddress("Mathura")
                .orderItems(new ArrayList<>())
                .build();

        OrderResponse response = OrderResponse.builder()
                .orderId(1L)
                .customerId(1L)
                .restaurantId(101L)
                .finalAmount(BigDecimal.valueOf(160))
                .paymentMode(PaymentMode.COD)
                .orderStatus(OrderStatus.PLACED)
                .deliveryAddress("Mathura")
                .build();

        when(orderRepository.findByIdWithItems(1L))
                .thenReturn(Optional.of(order));

        when(orderMapper.toOrderResponse(order))
                .thenReturn(response);

        OrderResponse result = orderService.getOrderById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getOrderId());
        assertEquals(OrderStatus.PLACED, result.getOrderStatus());
    }

    @Test
    void updateOrderStatus_ShouldUpdateSuccessfully() {

        UpdateOrderStatusRequest request = UpdateOrderStatusRequest.builder()
                .status(OrderStatus.CONFIRMED)
                .build();

        Order order = Order.builder()
                .orderId(1L)
                .orderStatus(OrderStatus.PLACED)
                .restaurantId(101L)
                .build();

        Order updatedOrder = Order.builder()
                .orderId(1L)
                .orderStatus(OrderStatus.CONFIRMED)
                .restaurantId(101L)
                .build();

        OrderResponse response = OrderResponse.builder()
                .orderId(1L)
                .orderStatus(OrderStatus.CONFIRMED)
                .build();

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(orderRepository.save(order))
                .thenReturn(updatedOrder);

        when(restaurantServiceClient.getRestaurantById(anyLong()))
                .thenReturn(null);

        when(orderMapper.toOrderResponse(updatedOrder))
                .thenReturn(response);

        OrderResponse result = orderService.updateOrderStatus(1L, request);

        assertNotNull(result);
        assertEquals(OrderStatus.CONFIRMED, result.getOrderStatus());

        verify(orderRepository, times(1)).save(order);
    }
}