package com.quickbite.order.service.impl;

import com.quickbite.order.client.CartServiceClient;
import com.quickbite.order.client.RestaurantServiceClient;
import com.quickbite.order.client.dto.ApiClientResponse;
import com.quickbite.order.client.dto.CartClientResponse;
import com.quickbite.order.client.dto.CartItemClientResponse;
import com.quickbite.order.client.dto.RestaurantClientResponse;
import com.quickbite.order.dto.request.AssignAgentRequest;
import com.quickbite.order.dto.request.PlaceOrderRequest;
import com.quickbite.order.dto.request.UpdateDeliveryStatusRequest;
import com.quickbite.order.dto.request.UpdateOrderStatusRequest;
import com.quickbite.order.dto.response.OrderResponse;
import com.quickbite.order.dto.response.OrderSummaryResponse;
import com.quickbite.order.entity.*;
import com.quickbite.order.event.OrderEventPublisher;
import com.quickbite.order.exception.OrderException;
import com.quickbite.order.exception.ResourceNotFoundException;
import com.quickbite.order.mapper.OrderMapper;
import com.quickbite.order.repository.OrderRepository;
import com.quickbite.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CartServiceClient cartServiceClient;
    private final OrderEventPublisher eventPublisher;
    private final OrderMapper orderMapper;
    private final RestaurantServiceClient restaurantServiceClient;

    @Override
    public OrderResponse placeOrder(PlaceOrderRequest request) {
        log.info("Placing order for customer {}", request.getCustomerId());

        CartClientResponse cart = fetchCart(request.getCustomerId());

        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new OrderException("Cannot place order with an empty cart");
        }

        Order order = Order.builder()
                .customerId(request.getCustomerId())
                .restaurantId(cart.getRestaurantId())
                .subTotal(cart.getSubTotal())
                .discountAmount(cart.getDiscountAmount() != null ? cart.getDiscountAmount() : BigDecimal.ZERO)
                .finalAmount(cart.getTotalPrice())
                .paymentMode(request.getPaymentMode())
                .orderStatus(OrderStatus.PLACED)
                .deliveryAddress(request.getDeliveryAddress())
                .specialInstructions(request.getSpecialInstructions())
                .promoCode(request.getPromoCode())
                .build();

        List<OrderItem> orderItems = cart.getItems().stream()
                .map(ci -> buildOrderItem(order, ci))
                .toList();

        order.getOrderItems().addAll(orderItems);

        Order saved = orderRepository.save(order);

        clearCartSafely(request.getCustomerId());

        Long restaurantOwnerId = fetchRestaurantOwnerId(saved.getRestaurantId());
        eventPublisher.publishOrderPlaced(saved, restaurantOwnerId);

        return orderMapper.toOrderResponse(saved);
    }

    @Override
    public OrderResponse reorderFromHistory(Long existingOrderId, Long customerId,
                                            String deliveryAddress, String paymentModeStr) {
        Order original = findOrderWithItems(existingOrderId);

        if (!original.getCustomerId().equals(customerId)) {
            throw new OrderException("Order does not belong to this customer");
        }

        PaymentMode paymentMode;
        try {
            paymentMode = PaymentMode.valueOf(paymentModeStr.toUpperCase());
        } catch (Exception e) {
            paymentMode = PaymentMode.COD;
        }

        Order reorder = Order.builder()
                .customerId(customerId)
                .restaurantId(original.getRestaurantId())
                .subTotal(original.getSubTotal())
                .discountAmount(BigDecimal.ZERO)
                .finalAmount(original.getSubTotal())
                .paymentMode(paymentMode)
                .orderStatus(OrderStatus.PLACED)
                .deliveryAddress(deliveryAddress)
                .build();

        List<OrderItem> reorderItems = original.getOrderItems().stream()
                .map(oi -> OrderItem.fromCartItem(
                        reorder,
                        oi.getMenuItemId(),
                        oi.getItemName(),
                        oi.getPriceAtOrder(),
                        oi.getQuantity(),
                        oi.getCustomization(),
                        oi.getImageUrl(),
                        oi.getIsVeg()
                ))
                .toList();

        reorder.getOrderItems().addAll(reorderItems);

        Order saved = orderRepository.save(reorder);

        Long restaurantOwnerId = fetchRestaurantOwnerId(saved.getRestaurantId());
        eventPublisher.publishOrderPlaced(saved, restaurantOwnerId);

        return orderMapper.toOrderResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long orderId) {
        return orderMapper.toOrderResponse(findOrderWithItems(orderId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderSummaryResponse> getOrdersByCustomer(Long customerId) {
        return orderMapper.toOrderSummaryResponseList(
                orderRepository.findByCustomerIdOrderByOrderDateDesc(customerId)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderSummaryResponse> getOrdersByRestaurant(Long restaurantId) {
        return orderMapper.toOrderSummaryResponseList(
                orderRepository.findByRestaurantIdOrderByOrderDateDesc(restaurantId)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderSummaryResponse> getActiveOrdersByCustomer(Long customerId) {
        return orderMapper.toOrderSummaryResponseList(
                orderRepository.findActiveOrdersByCustomer(customerId)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderSummaryResponse> getActiveOrdersByRestaurant(Long restaurantId) {
        return orderMapper.toOrderSummaryResponseList(
                orderRepository.findActiveOrdersByRestaurant(restaurantId)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderSummaryResponse> getOrdersByDeliveryAgent(Long agentId) {
        return orderMapper.toOrderSummaryResponseList(
                orderRepository.findByDeliveryAgentIdOrderByOrderDateDesc(agentId)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderSummaryResponse> getUnassignedOrders() {
        return orderMapper.toOrderSummaryResponseList(
                orderRepository.findUnassignedConfirmedOrders()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderSummaryResponse> getOrdersByStatus(OrderStatus status) {
        return orderMapper.toOrderSummaryResponseList(
                orderRepository.findByOrderStatusOrderByOrderDateAsc(status)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderSummaryResponse> getAllOrders() {
        return orderMapper.toOrderSummaryResponseList(orderRepository.findAll());
    }

    @Override
    public OrderResponse updateOrderStatus(Long orderId, UpdateOrderStatusRequest request) {
        Order order = findOrderById(orderId);

        order.transitionTo(request.getStatus());

        if (request.getStatus() == OrderStatus.CANCELLED && request.getReason() != null) {
            order.setCancellationReason(request.getReason());
        }

        Order saved = orderRepository.save(order);

        publishStatusEvent(saved, request.getStatus());

        return orderMapper.toOrderResponse(saved);
    }

    @Override
    public OrderResponse updateDeliveryStatus(Long orderId, UpdateDeliveryStatusRequest request) {
        Order order = findOrderById(orderId);

        if (order.getDeliveryAgentId() == null) {
            throw new OrderException("No delivery agent assigned to this order");
        }

        if (!order.getDeliveryAgentId().equals(request.getDeliveryAgentId())) {
            throw new OrderException("This delivery agent is not assigned to this order");
        }

        OrderStatus newStatus = request.getStatus();

        if (newStatus != OrderStatus.PICKED_UP &&
                newStatus != OrderStatus.ON_THE_WAY &&
                newStatus != OrderStatus.DELIVERED) {
            throw new OrderException(
                    "Delivery agent can only update PICKED_UP, ON_THE_WAY, or DELIVERED status"
            );
        }

        order.transitionTo(newStatus);

        Order saved = orderRepository.save(order);

        publishStatusEvent(saved, newStatus);

        return orderMapper.toOrderResponse(saved);
    }

    @Override
    public OrderResponse assignDeliveryAgent(Long orderId, AssignAgentRequest request) {
        Order order = findOrderById(orderId);

        if (order.getOrderStatus() != OrderStatus.READY_FOR_PICKUP) {
            throw new OrderException(
                    "Agent can only be assigned to READY_FOR_PICKUP orders. Current status: "
                            + order.getOrderStatus()
            );
        }

        if (order.getDeliveryAgentId() != null) {
            throw new OrderException("Order already has an assigned delivery agent");
        }

        order.setDeliveryAgentId(request.getDeliveryAgentId());

        Order saved = orderRepository.save(order);

        return orderMapper.toOrderResponse(saved);
    }

    @Override
    public OrderResponse cancelOrder(Long orderId, String reason) {
        Order order = findOrderById(orderId);

        if (!order.isCancellable()) {
            throw new OrderException(
                    "Order cannot be cancelled in status: " + order.getOrderStatus()
            );
        }

        order.transitionTo(OrderStatus.CANCELLED);
        order.setCancellationReason(reason);

        Order saved = orderRepository.save(order);

        Long restaurantOwnerId = fetchRestaurantOwnerId(saved.getRestaurantId());
        eventPublisher.publishOrderCancelled(saved, restaurantOwnerId);

        return orderMapper.toOrderResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public long countOrdersByRestaurant(Long restaurantId) {
        return orderRepository.countByRestaurantId(restaurantId);
    }

    @Override
    @Transactional(readOnly = true)
    public long countTotalOrders() {
        return orderRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public Double getTotalRevenueByRestaurant(Long restaurantId) {
        Double revenue = orderRepository.sumRevenueByRestaurant(restaurantId);
        return revenue != null ? revenue : 0.0;
    }

    private Order findOrderById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found with ID: " + orderId
                ));
    }

    private Order findOrderWithItems(Long orderId) {
        return orderRepository.findByIdWithItems(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found with ID: " + orderId
                ));
    }

    private CartClientResponse fetchCart(Long customerId) {
        ApiClientResponse<CartClientResponse> response =
                cartServiceClient.getCart(customerId);

        if (response == null || !response.isSuccess() || response.getData() == null) {
            throw new OrderException(
                    "Unable to fetch cart for customer " + customerId
            );
        }

        return response.getData();
    }

    private Long fetchRestaurantOwnerId(Long restaurantId) {
        ApiClientResponse<RestaurantClientResponse> response =
                restaurantServiceClient.getRestaurantById(restaurantId);

        if (response == null || !response.isSuccess() || response.getData() == null) {
            throw new OrderException(
                    "Unable to fetch restaurant owner for restaurantId: " + restaurantId
            );
        }

        return response.getData().getOwnerId();
    }

    private void clearCartSafely(Long customerId) {
        try {
            cartServiceClient.clearCart(customerId);
        } catch (Exception e) {
            log.warn("Could not clear cart for customer {}", customerId);
        }
    }

    private OrderItem buildOrderItem(Order order, CartItemClientResponse ci) {
        BigDecimal effectivePrice = ci.getEffectivePrice() != null
                ? ci.getEffectivePrice()
                : ci.getBasePrice();

        return OrderItem.fromCartItem(
                order,
                ci.getMenuItemId(),
                ci.getItemName(),
                effectivePrice,
                ci.getQuantity(),
                ci.getCustomization(),
                ci.getImageUrl(),
                ci.getIsVeg()
        );
    }

    private void publishStatusEvent(Order order, OrderStatus newStatus) {
        Long restaurantOwnerId = fetchRestaurantOwnerId(order.getRestaurantId());

        switch (newStatus) {
            case CONFIRMED ->
                    eventPublisher.publishOrderConfirmed(order, restaurantOwnerId);

            case PREPARING ->
                    eventPublisher.publishOrderPreparing(order, restaurantOwnerId);

            case READY_FOR_PICKUP ->
                    log.info("Order {} is ready for pickup", order.getOrderId());

            case PICKED_UP ->
                    eventPublisher.publishOrderPickedUp(order, restaurantOwnerId);

            case ON_THE_WAY ->
                    log.info("Order {} is on the way", order.getOrderId());

            case DELIVERED -> {
                if (order.getPaymentMode() == PaymentMode.COD) {
                    restaurantServiceClient.addRevenue(
                            order.getRestaurantId(),
                            order.getFinalAmount()
                    );

                    log.info(
                            "COD revenue {} added to restaurant {}",
                            order.getFinalAmount(),
                            order.getRestaurantId()
                    );
                }

                eventPublisher.publishOrderDelivered(order, restaurantOwnerId);
            }

            case CANCELLED ->
                    eventPublisher.publishOrderCancelled(order, restaurantOwnerId);

            default ->
                    log.debug("No event mapping for status {}", newStatus);
        }
    }
}