package com.quickbite.order.controller;

import com.quickbite.order.dto.request.AssignAgentRequest;
import com.quickbite.order.dto.request.PlaceOrderRequest;
import com.quickbite.order.dto.request.UpdateDeliveryStatusRequest;
import com.quickbite.order.dto.request.UpdateOrderStatusRequest;
import com.quickbite.order.dto.response.ApiResponse;
import com.quickbite.order.dto.response.OrderResponse;
import com.quickbite.order.dto.response.OrderSummaryResponse;
import com.quickbite.order.entity.OrderStatus;
import com.quickbite.order.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<OrderResponse>> placeOrder(
            @Valid @RequestBody PlaceOrderRequest request,
            HttpServletRequest servletRequest) {

        request.setCustomerId(getUserId(servletRequest));

        log.info("POST /orders customer={}, paymentMode={}",
                request.getCustomerId(), request.getPaymentMode());

        OrderResponse order = orderService.placeOrder(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Order placed successfully!", order));
    }

    @PostMapping("/{orderId}/reorder")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<OrderResponse>> reorder(
            @PathVariable Long orderId,
            @RequestParam String deliveryAddress,
            @RequestParam(defaultValue = "COD") String paymentMode,
            HttpServletRequest servletRequest) {

        Long customerId = getUserId(servletRequest);

        OrderResponse order = orderService.reorderFromHistory(
                orderId,
                customerId,
                deliveryAddress,
                paymentMode
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Reorder placed successfully!", order));
    }

    @GetMapping("/{orderId}")
    @PreAuthorize("hasAnyRole('CUSTOMER','RESTAURANT_OWNER','DELIVERY_AGENT','ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(@PathVariable Long orderId) {
        return ResponseEntity.ok(ApiResponse.success(orderService.getOrderById(orderId)));
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<List<OrderSummaryResponse>>> getOrdersByCustomer(
            @PathVariable Long customerId) {

        return ResponseEntity.ok(ApiResponse.success(
                orderService.getOrdersByCustomer(customerId)
        ));
    }

    @GetMapping("/customer/{customerId}/active")
    @PreAuthorize("hasRole('ADMIN') or hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<List<OrderSummaryResponse>>> getActiveOrdersByCustomer(
            @PathVariable Long customerId) {

        return ResponseEntity.ok(ApiResponse.success(
                "Active orders fetched",
                orderService.getActiveOrdersByCustomer(customerId)
        ));
    }

    @GetMapping("/restaurant/{restaurantId}")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER','ADMIN')")
    public ResponseEntity<ApiResponse<List<OrderSummaryResponse>>> getOrdersByRestaurant(
            @PathVariable Long restaurantId) {

        return ResponseEntity.ok(ApiResponse.success(
                orderService.getOrdersByRestaurant(restaurantId)
        ));
    }

    @GetMapping("/restaurant/{restaurantId}/active")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER','ADMIN')")
    public ResponseEntity<ApiResponse<List<OrderSummaryResponse>>> getActiveOrdersByRestaurant(
            @PathVariable Long restaurantId) {

        return ResponseEntity.ok(ApiResponse.success(
                "Active restaurant orders fetched",
                orderService.getActiveOrdersByRestaurant(restaurantId)
        ));
    }

    @GetMapping("/restaurant/{restaurantId}/revenue")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER','ADMIN')")
    public ResponseEntity<ApiResponse<Double>> getRestaurantRevenue(
            @PathVariable Long restaurantId) {

        return ResponseEntity.ok(ApiResponse.success(
                orderService.getTotalRevenueByRestaurant(restaurantId)
        ));
    }

    @GetMapping("/agent/{agentId}")
    @PreAuthorize("hasAnyRole('DELIVERY_AGENT','ADMIN')")
    public ResponseEntity<ApiResponse<List<OrderSummaryResponse>>> getOrdersByAgent(
            @PathVariable Long agentId) {

        return ResponseEntity.ok(ApiResponse.success(
                orderService.getOrdersByDeliveryAgent(agentId)
        ));
    }

    @GetMapping("/unassigned")
    @PreAuthorize("hasAnyRole('ADMIN','DELIVERY_AGENT')")
    public ResponseEntity<ApiResponse<List<OrderSummaryResponse>>> getUnassignedOrders() {
        return ResponseEntity.ok(ApiResponse.success(orderService.getUnassignedOrders()));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<OrderSummaryResponse>>> getAllOrders() {
        return ResponseEntity.ok(ApiResponse.success(orderService.getAllOrders()));
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<OrderSummaryResponse>>> getOrdersByStatus(
            @PathVariable OrderStatus status) {

        return ResponseEntity.ok(ApiResponse.success(orderService.getOrdersByStatus(status)));
    }

    @GetMapping("/count")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Long>> getTotalOrderCount() {
        return ResponseEntity.ok(ApiResponse.success(orderService.countTotalOrders()));
    }

    @PatchMapping("/{orderId}/status")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER','ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> updateOrderStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody UpdateOrderStatusRequest request,
            HttpServletRequest servletRequest) {

        String role = getRole(servletRequest);

        validateRestaurantStatusUpdateByRole(role, request.getStatus());

        log.info("PATCH /orders/{}/status status={}, role={}",
                orderId, request.getStatus(), role);

        return ResponseEntity.ok(ApiResponse.success(
                "Order status updated to " + request.getStatus(),
                orderService.updateOrderStatus(orderId, request)
        ));
    }

    @PatchMapping("/{orderId}/delivery-status")
    @PreAuthorize("hasAnyRole('DELIVERY_AGENT','ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> updateDeliveryStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody UpdateDeliveryStatusRequest request,
            HttpServletRequest servletRequest) {

        Long agentId = getUserId(servletRequest);
        String role = getRole(servletRequest);

        if (!"ADMIN".equals(role)) {
            request.setDeliveryAgentId(agentId);
        }

        validateDeliveryStatus(request.getStatus());

        log.info("PATCH /orders/{}/delivery-status status={}, agentId={}",
                orderId, request.getStatus(), request.getDeliveryAgentId());

        return ResponseEntity.ok(ApiResponse.success(
                "Delivery status updated to " + request.getStatus(),
                orderService.updateDeliveryStatus(orderId, request)
        ));
    }

    @PatchMapping("/{orderId}/assign-agent")
    @PreAuthorize("hasAnyRole('ADMIN','DELIVERY_AGENT')")
    public ResponseEntity<ApiResponse<OrderResponse>> assignAgent(
            @PathVariable Long orderId,
            @Valid @RequestBody AssignAgentRequest request,
            HttpServletRequest servletRequest) {

        String role = getRole(servletRequest);

        if ("DELIVERY_AGENT".equals(role)) {
            request.setDeliveryAgentId(getUserId(servletRequest));
        }

        log.info("PATCH /orders/{}/assign-agent agent={}",
                orderId, request.getDeliveryAgentId());

        return ResponseEntity.ok(ApiResponse.success(
                "Delivery agent assigned",
                orderService.assignDeliveryAgent(orderId, request)
        ));
    }

    @PatchMapping("/{orderId}/cancel")
    @PreAuthorize("hasRole('ADMIN') or hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(
            @PathVariable Long orderId,
            @RequestParam(required = false, defaultValue = "Cancelled by customer")
            @Size(max = 255) String reason) {

        log.info("PATCH /orders/{}/cancel", orderId);

        return ResponseEntity.ok(ApiResponse.success(
                "Order cancelled successfully",
                orderService.cancelOrder(orderId, reason)
        ));
    }

    private Long getUserId(HttpServletRequest request) {
        Object userId = request.getAttribute("userId");

        if (userId == null) {
            throw new IllegalStateException("User ID missing from JWT token");
        }

        if (userId instanceof Long id) return id;
        if (userId instanceof Integer id) return id.longValue();

        return Long.valueOf(userId.toString());
    }

    private String getRole(HttpServletRequest request) {
        Object role = request.getAttribute("role");

        if (role == null) {
            throw new IllegalStateException("Role missing from JWT token");
        }

        return role.toString().replace("ROLE_", "");
    }

    private void validateRestaurantStatusUpdateByRole(String role, OrderStatus status) {
        if ("ADMIN".equals(role)) {
            return;
        }

        if ("RESTAURANT_OWNER".equals(role)) {
            if (
                    status != OrderStatus.CONFIRMED &&
                            status != OrderStatus.PREPARING &&
                            status != OrderStatus.READY_FOR_PICKUP
            ) {
                throw new IllegalArgumentException(
                        "Restaurant owner can only update status to CONFIRMED, PREPARING, or READY_FOR_PICKUP"
                );
            }
            return;
        }

        throw new IllegalArgumentException("You are not allowed to update restaurant order status");
    }

    private void validateDeliveryStatus(OrderStatus status) {
        if (
                status != OrderStatus.PICKED_UP &&
                        status != OrderStatus.ON_THE_WAY &&
                        status != OrderStatus.DELIVERED
        ) {
            throw new IllegalArgumentException(
                    "Delivery agent can only update status to PICKED_UP, ON_THE_WAY, or DELIVERED"
            );
        }
    }
}